"""Synthesize quiet, original paper rustle/tear and reveal chimes for the UI mixer."""
import pathlib, tempfile, wave, subprocess
import numpy as np
root=pathlib.Path(__file__).resolve().parents[1]/'src/main/resources/assets/axial_cosmetics/sounds/advent'
root.mkdir(parents=True,exist_ok=True)
rate=44100;rng=np.random.default_rng(141225)
def encode(name,samples):
    samples=np.tanh(samples)*.35
    with tempfile.TemporaryDirectory() as directory:
        wav=pathlib.Path(directory)/'sound.wav'
        with wave.open(str(wav),'wb') as out:
            out.setnchannels(1);out.setsampwidth(2);out.setframerate(rate);out.writeframes((samples*32767).astype('<i2').tobytes())
        subprocess.run(['ffmpeg','-v','error','-y','-i',str(wav),'-ac','2','-c:a','vorbis','-strict','experimental','-q:a','5',str(root/(name+'.ogg'))],check=True)
t=np.arange(int(rate*1.35))/rate;noise=rng.normal(0,1,len(t));paper=noise-np.convolve(noise,np.ones(18)/18,'same');envelope=np.zeros_like(t)
for start,length,strength in [(0,.22,.13),(.19,.29,.17),(.43,.25,.15),(.67,.34,.23),(.95,.22,.13)]:
    phase=np.clip((t-start)/length,0,1);envelope+=strength*np.sin(phase*np.pi)**2
opening=paper*envelope*(.65+.35*np.sin(t*183)**2)
for start in [.66,.96]:opening+=.08*np.sin(2*np.pi*(170-45*(t-start))*t)*np.exp(-np.maximum(0,t-start)*55)*(t>=start)
encode('opening',opening)
t=np.arange(int(rate*.85))/rate;chime=np.zeros_like(t)
for delay,freq in [(0,660),(.08,880),(.16,1108.73),(.24,1320)]:
    u=np.maximum(0,t-delay);chime+=(t>=delay)*.18*np.sin(2*np.pi*freq*u)*np.exp(-u*7)*np.minimum(u*200,1)
encode('reveal',chime)
t=np.arange(int(rate*.07))/rate;encode('select',rng.normal(0,.09,len(t))*np.sin(np.pi*t/.07)**2*np.exp(-t*35))
