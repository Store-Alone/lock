# Defense Mode (Fabric 1.21.11) - client only

Kamera lock ke player atau mob. Tidak perlu dipasang di server.

## Siapa yang boleh pakai
- Host dunia sendiri (singleplayer / Open to LAN).
- Operator di server mana pun (dicek dari daftar command yang dikirim server, misalnya /gamemode).
- Non-operator di server orang: menu tidak terbuka dan lock tidak aktif.

## Build di GitHub
1. Buat repo baru, upload semua isi folder ini (termasuk `.github`).
2. Buka tab Actions, tunggu "Build Mod" selesai.
3. Download artifact `defensemode-jar`, ambil jar tanpa akhiran `-sources`.
4. Taruh di folder `mods` bersama Fabric API (client saja).

## Pakai
Tekan Shift kanan untuk membuka menu. Di daftar player/mob, scroll untuk melihat lainnya.
