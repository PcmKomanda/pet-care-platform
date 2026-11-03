# Lab 1 - Klasės + CRUD + GUI (checklist)

## Dizainas ir klasės

- [x] Suprojektuoti sistemos klasių diagramą, atitinkančią OOP principus ir leidžiančią paprastai kurti ir valdyti visus
      projekto objektus - **[2 balai]**
- [x] Aprašyti visas suprojektuotas klases, su tinkamai parinktais klasės kintamaisiais ir jų tipais; klasės turi būti
      tarpusavyje susijusios (pageidautinas kompozicijos arba agregacijos ryšys) - **[1 balas]**

## CRUD

- [ ] Kiekvienai klasei realizuoti CRUD funkcijas:
  - [ ] **C - Create**: naujo objekto kūrimas / sudedamojo objekto pridėjimas
  - [ ] **R - Read**: duomenų apie objektą gavimas
  - [ ] **U - Update**: objekto duomenų atnaujinimas
  - [ ] **D - Delete**: objekto šalinimas (ne objekto naikinimas, o jį sudarančių kitų objektų šalinimas)
- [ ] Vartotojui leista valdyti (vykdyti CRUD) su **visais** sistemos objektais

### User

- [x] **C - Create:** Realizuoti konstruktorius vartotojui sukurti.
- [x] **R - Read:** Realizuoti get metodus vartotojo informacijai gauti.
- [x] **U - Update:** Realizuoti `updateProfile()` vartotojo profiliui atnaujinti.
- [x] **U - Update:** Realizuoti `changePassword()` slaptažodžiui pakeisti.
- [x] **U - Update:** Realizuoti `blockAccount()` ir `unblockAccount()` paskyros būsenai pakeisti.
- [x] **U - Update:** Realizuoti `changeRole()` vartotojo vaidmeniui pakeisti.
- [x] **C - Create:** Realizuoti `addPet()` augintiniui priskirti vartotojui.
- [x] **R - Read:** Realizuoti `getPets()` vartotojo augintiniams gauti.
- [x] **D - Delete:** Realizuoti `removePet()` augintiniui nuo vartotojo atskirti.
- [x] Realizuoti vartotojo duomenų validaciją.
- [x] Užtikrinti, kad augintinių sąrašo nebūtų galima tiesiogiai keisti iš išorės.

### Pet

- [x] **C - Create:** Realizuoti konstruktorius augintiniui sukurti.
- [x] **R - Read:** Realizuoti get metodus augintinio informacijai gauti.
- [x] **U - Update:** Realizuoti `updateDetails()` augintinio informacijai atnaujinti.
- [x] **U - Update:** Realizuoti `changeOwner()` augintinio savininkui pakeisti.
- [x] Realizuoti `calculateAge()` augintinio amžiui apskaičiuoti.
- [x] Realizuoti augintinio duomenų validaciją.
- [x] Užtikrinti, kad pakeitus augintinio savininką būtų atnaujintas ir vartotojo augintinių sąrašas.
- [ ] **D - Delete:** Realizuoti augintinio pašalinimą iš sistemos.

### Company (Įmonė)

- [x] **C - Create:** Realizuoti konstruktorius įmonei sukurti.
- [x] **R - Read:** Realizuoti get metodus ir įmonės informacijos gavimą.
- [x] **U - Update:** Realizuoti `updateDetails()` įmonės informacijai atnaujinti.
- [ ] **C - Create:** Realizuoti `addService()` paslaugai pridėti.
- [ ] **U - Update:** Realizuoti `deactivateService()` paslaugai deaktyvuoti.
- [ ] **R - Read:** Realizuoti `getWorkHours()` darbo valandoms gauti.
- [ ] Realizuoti `isOpenAt()` įmonės darbo laikui patikrinti.
- [x] Realizuoti įmonės duomenų validaciją.
- [ ] **D - Delete:** Realizuoti įmonės sudėtinių objektų šalinimą pagal verslo taisykles.

### WorkHours (Darbo laikas)

- [ ] **C - Create:** Realizuoti konstruktorius darbo laikui sukurti.
- [ ] **R - Read:** Realizuoti get metodus darbo laikui gauti.
- [ ] **U - Update:** Realizuoti `updateDetails()` darbo laikui atnaujinti.
- [ ] **D - Delete:** Realizuoti darbo laiko įrašų šalinimą.
- [ ] Realizuoti darbo laiko validaciją.
- [ ] Užtikrinti, kad darbo laikas priklausytų arba įmonei, arba prižiūrėtojui.

### Service (Paslauga)

- [ ] **C - Create:** Realizuoti konstruktorius paslaugai sukurti.
- [ ] **R - Read:** Realizuoti get metodus paslaugos informacijai gauti.
- [ ] **U - Update:** Realizuoti `updateDetails()` paslaugos informacijai atnaujinti.
- [ ] **U - Update:** Realizuoti `changeStatus()` paslaugos būsenai pakeisti.
- [ ] **C - Create:** Realizuoti `addTimeSlot()` laiko intervalui pridėti.
- [ ] **R - Read:** Realizuoti `checkAvailability()` paslaugos prieinamumui patikrinti.
- [ ] Realizuoti paslaugos duomenų validaciją.
- [ ] Realizuoti prižiūrėtojų priskyrimą paslaugoms.
- [ ] **D - Delete:** Realizuoti laiko intervalų šalinimą; neleisti pašalinti paslaugų, turinčių rezervacijų istoriją.

### ServiceTimeSlot (Paslaugos laiko intervalas)

- [ ] **C - Create:** Realizuoti konstruktorius laiko intervalui sukurti.
- [ ] **R - Read:** Realizuoti get metodus laiko intervalo informacijai gauti.
- [ ] **U - Update:** Realizuoti `updateDetails()` laiko intervalo informacijai atnaujinti.
- [ ] **U - Update:** Realizuoti `markAsUnavailable()` ir `markAsAvailable()` prieinamumui keisti.
- [ ] **D - Delete:** Realizuoti laiko intervalų šalinimą.
- [ ] Patikrinti, ar pabaigos laikas yra vėlesnis už pradžios laiką.
- [ ] Patikrinti, ar kaina ir maksimalus gyvūnų skaičius yra teigiami.
- [ ] Neleisti sumažinti maksimalaus gyvūnų skaičiaus žemiau jau atliktų rezervacijų skaičiaus.

### Reservation (Rezervacija)

- [ ] **C - Create:** Realizuoti konstruktorius rezervacijai sukurti.
- [ ] **R - Read:** Realizuoti get metodus rezervacijos informacijai gauti.
- [ ] **U - Update:** Realizuoti `cancel()`, `confirm()`, `reject()`, `start()` ir `complete()` rezervacijos būsenai keisti.
- [ ] **U - Update:** Realizuoti rezervacijos informacijos atnaujinimą, kai tai leidžiama.
- [ ] **D - Delete:** Realizuoti rezervacijos atšaukimą arba šalinimą pagal verslo taisykles.
- [ ] Patikrinti, ar pasirinktas augintinis atitinka paslaugos reikalavimus.
- [ ] Patikrinti, ar pasirinktas laiko intervalas turi laisvų vietų.
- [ ] Išsaugoti rezervacijos sukūrimo metu galiojusią kainą `bookedPrice` kintamajame.
- [ ] Realizuoti leistinų rezervacijos būsenų perėjimų tikrinimą.

### ServiceReport (Paslaugos ataskaita)

- [ ] **C - Create:** Realizuoti konstruktorius ataskaitai sukurti.
- [ ] **R - Read:** Realizuoti get metodus ataskaitos informacijai gauti.
- [ ] **U - Update:** Realizuoti `startService()` ir `endService()` paslaugos vykdymo laikui registruoti.
- [ ] **U - Update:** Realizuoti `addIncident()` incidentui užregistruoti.
- [ ] **U - Update:** Realizuoti `markPetFed()` augintinio maitinimui pažymėti.
- [ ] **U - Update:** Realizuoti `addDistanceWalked()` nueitam atstumui įrašyti.
- [ ] **D - Delete:** Realizuoti ataskaitos šalinimą pagal verslo taisykles.
- [ ] Realizuoti ataskaitos duomenų validaciją.
- [ ] Užtikrinti, kad ataskaita priklausytų teisingai rezervacijai.

### ServicePhoto (Paslaugos nuotrauka)

- [ ] **C - Create:** Realizuoti konstruktorius nuotraukai pridėti prie paslaugos ataskaitos.
- [ ] **R - Read:** Realizuoti get metodus nuotraukos informacijai gauti.
- [ ] **U - Update:** Realizuoti nuotraukos URL ir aprašymo atnaujinimą.
- [ ] **D - Delete:** Realizuoti nuotraukos pašalinimą iš paslaugos ataskaitos.
- [ ] Realizuoti failo URL ir įkelto failo informacijos validaciją.
- [ ] Užtikrinti, kad kiekviena nuotrauka priklausytų teisingai paslaugos ataskaitai.

### Review (Atsiliepimas)

- [ ] **C - Create:** Realizuoti konstruktorius atsiliepimui sukurti.
- [ ] **R - Read:** Realizuoti get metodus atsiliepimams gauti.
- [ ] **U - Update:** Realizuoti `updateReview()` atsiliepimui atnaujinti.
- [ ] **U - Update:** Realizuoti `deactivate()` atsiliepimui deaktyvuoti.
- [ ] **D - Delete:** Realizuoti atsiliepimo šalinimą pagal moderavimo taisykles.
- [ ] Patikrinti, ar įvertinimas yra nuo 1 iki 5.
- [ ] Leisti rašyti atsiliepimus tik apie užbaigtas rezervacijas.
- [ ] Užtikrinti, kad kiekvienas rezervacijos dalyvis galėtų pateikti tik vieną atsiliepimą.
- [ ] Užtikrinti, kad atsiliepimas būtų skirtas arba vartotojui, arba įmonei, bet ne abiem kartu.

### Message (Pranešimas)

- [ ] **C - Create:** Realizuoti konstruktorius pranešimui sukurti.
- [ ] **C - Create:** Realizuoti `send()` pranešimui išsiųsti.
- [ ] **R - Read:** Realizuoti get metodus pranešimams ir pokalbiams gauti.
- [ ] **U - Update:** Realizuoti `markAsRead()` pranešimui perskaitytu pažymėti.
- [ ] **U - Update:** Realizuoti `editContent()` pranešimo turiniui redaguoti.
- [ ] **D - Delete:** Realizuoti pranešimų šalinimą pagal pasirinktą šalinimo politiką.
- [ ] Realizuoti siuntėjo, gavėjo ir pranešimo turinio validaciją.
- [ ] Registruoti išsiuntimo, perskaitymo ir redagavimo laikus.
- [ ] Užtikrinti, kad pranešimas būtų susietas su teisinga rezervacija.

### Comment (Komentaras)

- [ ] **C - Create:** Realizuoti konstruktorius komentarui sukurti.
- [ ] **R - Read:** Realizuoti get metodus komentarams ir atsakymams gauti.
- [ ] **U - Update:** Realizuoti `editContent()` komentaro turiniui redaguoti.
- [ ] **D - Delete:** Realizuoti `delete()` loginiam komentaro pašalinimui.
- [ ] Realizuoti įdėtinius atsakymus naudojant ryšį su pirminiu komentaru.
- [ ] Užtikrinti, kad vartotojas galėtų redaguoti tik savo komentarus.
- [ ] Leisti administratoriams moderuoti ir šalinti netinkamus komentarus.
- [ ] Užtikrinti, kad komentaras būtų rodomas arba vartotojo, arba įmonės profilyje, bet ne abiejuose kartu.

## Grafinė vartotojo sąsaja

- [ ] Vienas pagrindinis langas ir bent po 1 iššokantį langą (perspėjimo ar klaidos pranešimas, spalvos ar failo
      pasirinkimo dialogas) ir 1 papildomą langą - **[1 balas]**
- [ ] Panaudotas meniu arba tab'ų juosta atskirų sistemos dalių valdymui - **[1 balas]**
- [ ] Naudojami standartiniai elementai: duomenų įvedimo laukai, mygtukai ir pan. - **[1 balas]**
- [ ] Panaudoti sudėtingesni grafiniai elementai: lentelė, pasirinkimų sąrašas (su sugeneruotomis iš turimų duomenų
      reikšmėmis, o ne statinėmis) ir pan. - **[1 balas]**
- [ ] Realizuota duomenų įvedimo kontrolė ir klaidų pranešimai - **[1 balas]**
- [ ] CRUD funkcionalumas grafinėje vartotojo sąsajoje - **[2 balai]**
