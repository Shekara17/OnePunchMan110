# One Punch Man 110 – Android projekat

Ovo je izvorni Android Studio projekat (Java, bez dodatnih biblioteka).

## Podešavanje izazova
- Prvi dan: 29.12.2026.
- Posljednji dan: 17.04.2027.
- Ciljevi: 100 sklekova, 100 trbušnjaka, 100 čučnjeva i 8.000 koraka dnevno.
- Podsjetnik: podrazumijevano 19:00, promjenjivo u aplikaciji.
- Podaci se čuvaju lokalno na telefonu.

## Kako napraviti APK
1. Raspakuj ZIP na računaru.
2. Otvori Android Studio i izaberi **Open**, pa folder `OnePunchMan110`.
3. Sačekaj Gradle Sync (potrebna je internet veza za preuzimanje Android Gradle plugina).
4. Izaberi **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. APK će biti u `app/build/outputs/apk/debug/app-debug.apk`.
6. Prenesi APK na Android telefon i instaliraj. Ako Android pita, dozvoli instalaciju iz tog izvora.

Napomena: podsjetnik koristi Android alarm/notification sistem. Na Androidu 13+ dozvoli obavještenja. Na nekim telefonima je potrebno dozvoliti aplikaciji rad u pozadini ili tačne alarme.

## Važno
Ovaj ZIP sadrži izvorni projekat, ne već kompajliran APK. U ovom okruženju Android SDK/Gradle alat nije instaliran, pa APK nije moguće pošteno isporučiti kao gotov fajl.
