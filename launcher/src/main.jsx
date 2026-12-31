import { useEffect, useState } from 'react';
import { createRoot } from 'react-dom/client';
import './style.css';

function App() {
  const [mods, setMods] = useState([]);
  const [ram, setRam] = useState(4);
  const [status, setStatus] = useState('Close the Minecraft Launcher, then press Install.');
  const [busy, setBusy] = useState(false);

  useEffect(() => { window.doom.list().then(setMods); }, []);

  async function run(task) {
    setBusy(true);
    try {
      const result = await task();
      if (Array.isArray(result)) setMods(result);
      else { setStatus(result); setMods(await window.doom.list()); }
    } catch (e) {
      setStatus(e.message);
    }
    setBusy(false);
  }

  return (
    <main>
      <h1>DOOM CLIENT</h1>
      <p className="tag">VICTORY IS INEVITABLE.</p>
      <section>
        <label>RAM: {ram} GB
          <input type="range" min="2" max="16" value={ram} onChange={(e) => setRam(e.target.value)} />
        </label>
        <button disabled={busy} onClick={() => run(() => window.doom.install(ram))}>Install / Update</button>
        <button className="play" disabled={busy} onClick={() => run(window.doom.play)}>PLAY</button>
        <p>{busy ? 'Working…' : status}</p>
      </section>
      <section>
        <h2>Mods ({mods.length})</h2>
        <button disabled={busy} onClick={() => run(window.doom.add)}>Add .jar</button>
        {mods.map((name) => (
          <div className="mod" key={name}>
            <span>{name}</span>
            <button onClick={() => run(() => window.doom.toggle(name))}>{name.endsWith('.disabled') ? 'Enable' : 'Disable'}</button>
            <button onClick={() => run(() => window.doom.remove(name))}>Delete</button>
          </div>
        ))}
      </section>
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);
