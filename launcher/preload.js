const { contextBridge, ipcRenderer } = require('electron');
const call = (name) => (arg) => ipcRenderer.invoke(name, arg);
contextBridge.exposeInMainWorld('doom', {
  list: call('list'), add: call('add'), toggle: call('toggle'),
  remove: call('remove'), install: call('install'), play: call('play'),
});
