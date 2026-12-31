const { app, BrowserWindow, ipcMain, dialog, shell } = require('electron');
const fs = require('fs/promises');
const fsSync = require('fs');
const path = require('path');
const { spawn } = require('child_process');

const MC = '1.21.11';
const LOADER = '0.18.4';
const VERSION_ID = `fabric-loader-${LOADER}-${MC}`;
const minecraft = () => path.join(app.getPath('appData'), '.minecraft');
const gameDir = () => path.join(app.getPath('appData'), '.doomclient');
const modsDir = () => path.join(gameDir(), 'mods');

function modPath(name) {
  if (typeof name !== 'string' || name !== path.basename(name) || !/\.jar(\.disabled)?$/.test(name)) {
    throw new Error('Invalid mod file name');
  }
  return path.join(modsDir(), name);
}

async function list() {
  await fs.mkdir(modsDir(), { recursive: true });
  return (await fs.readdir(modsDir())).filter((f) => /\.jar(\.disabled)?$/.test(f));
}

async function get(url) {
  const res = await fetch(url, { headers: { 'User-Agent': 'doom-client-launcher/0.2' } });
  if (!res.ok) throw new Error(`Download failed (${res.status}): ${url}`);
  return res;
}

async function install(ram) {
  const gb = Math.min(16, Math.max(2, Math.floor(Number(ram)) || 4));
  const profilesFile = path.join(minecraft(), 'launcher_profiles.json');
  if (!fsSync.existsSync(profilesFile)) {
    throw new Error('Open the official Minecraft Launcher once, close it, then try again.');
  }
  await list();

  const versionDir = path.join(minecraft(), 'versions', VERSION_ID);
  await fs.mkdir(versionDir, { recursive: true });
  const meta = await get(`https://meta.fabricmc.net/v2/versions/loader/${MC}/${LOADER}/profile/json`);
  await fs.writeFile(path.join(versionDir, `${VERSION_ID}.json`), await meta.text());

  if (!(await list()).some((f) => f.startsWith('fabric-api'))) {
    const query = `game_versions=${encodeURIComponent(`["${MC}"]`)}&loaders=${encodeURIComponent('["fabric"]')}`;
    const versions = await (await get(`https://api.modrinth.com/v2/project/fabric-api/version?${query}`)).json();
    const file = versions[0]?.files.find((f) => f.primary) ?? versions[0]?.files[0];
    if (!file) throw new Error('Fabric API not found for this version');
    const data = Buffer.from(await (await get(file.url)).arrayBuffer());
    await fs.writeFile(modPath(file.filename), data);
  }

  await fs.copyFile(profilesFile, `${profilesFile}.doom-backup`);
  const json = JSON.parse(await fs.readFile(profilesFile, 'utf8'));
  json.profiles ??= {};
  json.profiles['doom-client'] = {
    name: 'DOOM Client', type: 'custom', lastVersionId: VERSION_ID,
    gameDir: gameDir(), javaArgs: `-Xmx${gb}G`, lastUsed: new Date().toISOString(),
  };
  await fs.writeFile(profilesFile, JSON.stringify(json, null, 2));
  return 'DOOM Client profile installed.';
}

async function play() {
  const exe = 'C:\\Program Files (x86)\\Minecraft Launcher\\MinecraftLauncher.exe';
  const [cmd, args] = fsSync.existsSync(exe)
    ? [exe, []]
    : ['explorer.exe', ['shell:AppsFolder\\Microsoft.4297127D64EC6_8wekyb3d8bbwe!Minecraft']];
  spawn(cmd, args, { detached: true, stdio: 'ignore' }).unref();
  return 'Opening Minecraft Launcher. Pick the DOOM Client profile and press Play.';
}

ipcMain.handle('list', list);
ipcMain.handle('install', (_, ram) => install(ram));
ipcMain.handle('play', play);
ipcMain.handle('add', async () => {
  await list();
  const picked = await dialog.showOpenDialog({
    properties: ['openFile', 'multiSelections'], filters: [{ name: 'Fabric mods', extensions: ['jar'] }],
  });
  for (const file of picked.filePaths) await fs.copyFile(file, modPath(path.basename(file)));
  return list();
});
ipcMain.handle('toggle', async (_, name) => {
  const next = name.endsWith('.disabled') ? name.slice(0, -9) : `${name}.disabled`;
  await fs.rename(modPath(name), modPath(next));
  return list();
});
ipcMain.handle('remove', async (_, name) => {
  await shell.trashItem(modPath(name));
  return list();
});

app.whenReady().then(() => {
  const win = new BrowserWindow({
    width: 960, height: 640, backgroundColor: '#080B09', autoHideMenuBar: true,
    webPreferences: { preload: path.join(__dirname, 'preload.js'), contextIsolation: true, nodeIntegration: false },
  });
  win.loadFile(path.join(__dirname, 'dist', 'index.html'));
});
app.on('window-all-closed', () => app.quit());
