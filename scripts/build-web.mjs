// アプリに入れるファイルを www/ にまとめる(Capacitor は www/ の中身をアプリに内蔵する)。
// ゲーム本体は index.html 1ファイルなので、コピーするだけ。
import { cpSync, mkdirSync, rmSync } from 'node:fs';

const FILES = ['index.html', 'privacy.html', 'manifest.webmanifest', 'icons'];

rmSync('www', { recursive: true, force: true });
mkdirSync('www');
for (const f of FILES) cpSync(f, `www/${f}`, { recursive: true });
console.log('www/ を作成しました:', FILES.join(', '));
