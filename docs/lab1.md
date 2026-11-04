# Lab 1 - Klasės + CRUD + GUI (checklist)

## Dizainas ir klasės

- [x] Suprojektuoti sistemos klasių diagramą, atitinkančią OOP principus ir leidžiančią paprastai kurti ir valdyti visus
      projekto objektus - **[2 balai]**
- [x] Aprašyti visas suprojektuotas klases, su tinkamai parinktais klasės kintamaisiais ir jų tipais; klasės turi būti
      tarpusavyje susijusios (pageidautinas kompozicijos arba agregacijos ryšys) - **[1 balas]**

## CRUD

- [x] Kiekvienai klasei realizuoti CRUD funkcijas:
  - [x] **C - Create**: naujo objekto kūrimas / sudedamojo objekto pridėjimas
  - [x] **R - Read**: duomenų apie objektą gavimas
  - [x] **U - Update**: objekto duomenų atnaujinimas
  - [x] **D - Delete**: objekto šalinimas (ne objekto naikinimas, o jį sudarančių kitų objektų šalinimas)
- [ ] Vartotojui leista valdyti (vykdyti CRUD) su **visais** sistemos objektais - _GUI CRUD atliktas: User, Pet, Company,
      Service, ServiceTimeSlot, WorkHours, VacationPeriod, Reservation, Review, ServiceReport, Comment; trūksta Message,
      ServicePhoto skyrių GUI (Break valdomas per darbo laiko formą)_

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
- [x] **D - Delete:** Realizuoti augintinio pašalinimą iš sistemos - _šeimininko "My pets" skyriaus Delete mygtukas
      (MyPetsController.onDeleteClick, per PetRepository.delete)_

### Company (Įmonė)

- [x] **C - Create:** Realizuoti konstruktorius įmonei sukurti.
- [x] **R - Read:** Realizuoti get metodus ir įmonės informacijos gavimą.
- [x] **U - Update:** Realizuoti `updateDetails()` įmonės informacijai atnaujinti.
- [x] **C - Create:** Realizuoti `addService()` paslaugai pridėti.
- [x] **U - Update:** Realizuoti `deactivateService()` paslaugai deaktyvuoti.
- [x] **R - Read:** Realizuoti `getWorkHours()` darbo valandoms gauti.
- [x] Realizuoti `isOpenAt()` įmonės darbo laikui patikrinti.
- [x] Realizuoti įmonės duomenų validaciją.
- [x] **D - Delete:** Realizuoti įmonės sudėtinių objektų šalinimą pagal verslo taisykles - _admin įmonių skyriaus
      Delete mygtukas (CompaniesController.onDeleteClick, per CompanyRepository.delete)_

### WorkHours (Darbo laikas)

- [x] **C - Create:** Realizuoti konstruktorius darbo laikui sukurti.
- [x] **R - Read:** Realizuoti get metodus darbo laikui gauti.
- [x] **U - Update:** Realizuoti `updateDetails()` darbo laikui atnaujinti.
- [x] **D - Delete:** Realizuoti darbo laiko įrašų šalinimą - _įmonės vadovo grafiko skyriaus Delete mygtukas
      (ScheduleController.onDeleteWorkHoursClick, per WorkHoursRepository.delete)_
- [x] Realizuoti darbo laiko validaciją.
- [ ] Užtikrinti, kad darbo laikas priklausytų arba įmonei, arba prižiūrėtojui - _modelis šiuo metu palaiko tik įmonei
      priklausantį darbo laiką_

### Service (Paslauga)

- [x] **C - Create:** Realizuoti konstruktorius paslaugai sukurti.
- [x] **R - Read:** Realizuoti get metodus paslaugos informacijai gauti.
- [x] **U - Update:** Realizuoti `updateDetails()` paslaugos informacijai atnaujinti.
- [x] **U - Update:** Realizuoti `changeStatus()` paslaugos būsenai pakeisti.
- [x] **C - Create:** Realizuoti `addTimeSlot()` laiko intervalui pridėti.
- [x] **R - Read:** Realizuoti `checkAvailability()` paslaugos prieinamumui patikrinti.
- [x] Realizuoti paslaugos duomenų validaciją.
- [x] Realizuoti prižiūrėtojų priskyrimą paslaugoms.
- [x] **D - Delete:** Realizuoti laiko intervalų šalinimą; neleisti pašalinti paslaugų, turinčių rezervacijų istoriją.

### ServiceTimeSlot (Paslaugos laiko intervalas)

- [x] **C - Create:** Realizuoti konstruktorius laiko intervalui sukurti.
- [x] **R - Read:** Realizuoti get metodus laiko intervalo informacijai gauti.
- [x] **U - Update:** Realizuoti `updateDetails()` laiko intervalo informacijai atnaujinti.
- [x] **U - Update:** Realizuoti `markAsUnavailable()` ir `markAsAvailable()` prieinamumui keisti.
- [x] **D - Delete:** Realizuoti laiko intervalų šalinimą.
- [x] Patikrinti, ar pabaigos laikas yra vėlesnis už pradžios laiką.
- [x] Patikrinti, ar kaina ir maksimalus gyvūnų skaičius yra teigiami.
- [x] Neleisti sumažinti maksimalaus gyvūnų skaičiaus žemiau jau atliktų rezervacijų skaičiaus.

### Reservation (Rezervacija)

- [x] **C - Create:** Realizuoti konstruktorius rezervacijai sukurti.
- [x] **R - Read:** Realizuoti get metodus rezervacijos informacijai gauti.
- [x] **U - Update:** Realizuoti `cancel()`, `confirm()`, `reject()`, `start()` ir `complete()` rezervacijos būsenai keisti.
- [x] **U - Update:** Realizuoti rezervacijos informacijos atnaujinimą, kai tai leidžiama.
- [x] **D - Delete:** Realizuoti rezervacijos atšaukimą arba šalinimą pagal verslo taisykles - _admin rezervacijų skyriaus
      Delete mygtukas (ReservationsController.onDeleteClick); atšaukimas šeimininko ir vadovo skyriuose_
- [x] Patikrinti, ar pasirinktas augintinis atitinka paslaugos reikalavimus.
- [x] Patikrinti, ar pasirinktas laiko intervalas turi laisvų vietų.
- [x] Išsaugoti rezervacijos sukūrimo metu galiojusią kainą `bookedPrice` kintamajame.
- [x] Realizuoti leistinų rezervacijos būsenų perėjimų tikrinimą.

### ServiceReport (Paslaugos ataskaita)

- [x] **C - Create:** Realizuoti konstruktorius ataskaitai sukurti.
- [x] **R - Read:** Realizuoti get metodus ataskaitos informacijai gauti.
- [x] **U - Update:** Realizuoti `startService()` ir `endService()` paslaugos vykdymo laikui registruoti.
- [x] **U - Update:** Realizuoti `addIncident()` incidentui užregistruoti.
- [x] **U - Update:** Realizuoti `markPetFed()` augintinio maitinimui pažymėti.
- [x] **U - Update:** Realizuoti `addDistanceWalked()` nueitam atstumui įrašyti.
- [x] **D - Delete:** Realizuoti ataskaitos šalinimą pagal verslo taisykles.
- [x] Realizuoti ataskaitos duomenų validaciją.
- [x] Užtikrinti, kad ataskaita priklausytų teisingai rezervacijai.

### ServicePhoto (Paslaugos nuotrauka)

- [x] **C - Create:** Realizuoti konstruktorius nuotraukai pridėti prie paslaugos ataskaitos.
- [x] **R - Read:** Realizuoti get metodus nuotraukos informacijai gauti.
- [ ] **U - Update:** Realizuoti nuotraukos URL ir aprašymo atnaujinimą - _yra tik setDescription(); URL atnaujinimo nėra_
- [ ] **D - Delete:** Realizuoti nuotraukos pašalinimą iš paslaugos ataskaitos.
- [x] Realizuoti failo URL ir įkelto failo informacijos validaciją.
- [x] Užtikrinti, kad kiekviena nuotrauka priklausytų teisingai paslaugos ataskaitai.

### Review (Atsiliepimas)

- [x] **C - Create:** Realizuoti konstruktorius atsiliepimui sukurti.
- [x] **R - Read:** Realizuoti get metodus atsiliepimams gauti.
- [x] **U - Update:** Realizuoti `updateReview()` atsiliepimui atnaujinti - _šeimininkas redaguoja per dialogo formą,
      admin - tiesiogiai lentelėje (įvertinimas, komentaras, aktyvumas per activate()/deactivate())_
- [x] **U - Update:** Realizuoti `deactivate()` atsiliepimui deaktyvuoti - _admin redaguoja aktyvumo stulpelį lentelėje_
- [x] **D - Delete:** Realizuoti atsiliepimo šalinimą pagal moderavimo taisykles - _savininkas pašalina savo atsiliepimą
      per "My reviews" skyrių (patvirtinimo dialogas + ReviewRepository.delete)_
- [x] Patikrinti, ar įvertinimas yra nuo 1 iki 5.
- [x] Leisti rašyti atsiliepimus tik apie užbaigtas rezervacijas.
- [x] Užtikrinti, kad kiekvienas rezervacijos dalyvis galėtų pateikti tik vieną atsiliepimą.
- [x] Užtikrinti, kad atsiliepimas būtų skirtas arba vartotojui, arba įmonei, bet ne abiem kartu.

### Message (Pranešimas)

- [x] **C - Create:** Realizuoti konstruktorius pranešimui sukurti.
- [x] **R - Read:** Realizuoti get metodus pranešimams ir pokalbiams gauti.
- [x] **U - Update:** Realizuoti `markAsRead()` pranešimui perskaitytu pažymėti.
- [x] **U - Update:** Realizuoti `editContent()` pranešimo turiniui redaguoti.
- [x] **D - Delete:** Realizuoti pranešimų šalinimą pagal pasirinktą šalinimo politiką - _šalinimo politika:
      pranešimą gali pašalinti tik jo siuntėjas ("Delete" mygtukas su patvirtinimu bendrame "Messages" skyriuje)_
- [x] Realizuoti siuntėjo, gavėjo ir pranešimo turinio validaciją.
- [x] Registruoti išsiuntimo, perskaitymo ir redagavimo laikus.
- [x] Užtikrinti, kad pranešimas būtų susietas su teisinga rezervacija.

### Comment (Komentaras)

- [x] **C - Create:** Realizuoti konstruktorius komentarui sukurti.
- [x] **R - Read:** Realizuoti get metodus komentarams ir atsakymams gauti.
- [x] **U - Update:** Realizuoti `editContent()` komentaro turiniui redaguoti.
- [x] **D - Delete:** Realizuoti `delete()` loginiam komentaro pašalinimui.
- [x] Realizuoti įdėtinius atsakymus naudojant ryšį su pirminiu komentaru.
- [x] Užtikrinti, kad vartotojas galėtų redaguoti tik savo komentarus - _profilio komentarų dialoge
      (bendra ProfileCommentsController) redagavimo mygtukas rodomas tik autoriui_
- [x] Leisti administratoriams moderuoti ir šalinti netinkamus komentarus - _admin komentarų lentelėje turinio
      redagavimas (inline) ir loginis šalinimas (Delete mygtukas); komentarus rašo visi vartotojai įmonių ir
      darbuotojų profiliuose (pet owner: Companies -> Comments ir Companies -> Employees -> Comments; vadovas:
      My company -> Company comments ir Employee comments (taip pat Company settings -> View comments bei
      Employees -> Comments); darbuotojas: My company -> Company comments ir Employee comments), atsakymai
      į komentarus_
- [x] Užtikrinti, kad komentaras būtų rodomas arba vartotojo, arba įmonės profilyje, bet ne abiejuose kartu.

## Grafinė vartotojo sąsaja

- [x] Vienas pagrindinis langas ir bent po 1 iššokantį langą (perspėjimo ar klaidos pranešimas, spalvos ar failo
      pasirinkimo dialogas) ir 1 papildomą langą - **[1 balas]** - _pagrindinis langas, klaidos/patvirtinimo alertai
      (DB nepasiekiamas, redagavimo atmetimas, šalinimo patvirtinimas) ir modaliniai papildomi langai (vartotojo,
      įmonės, paslaugos, augintinio, rezervacijos, atsiliepimo formos, prižiūrėtojo priskyrimo dialogas)_
- [x] Panaudotas meniu arba tab'ų juosta atskirų sistemos dalių valdymui - **[1 balas]** - _kairės pusės navigacijos
      juosta (sidebar) kiekvienos rolės vaizde_
- [x] Naudojami standartiniai elementai: duomenų įvedimo laukai, mygtukai ir pan. - **[1 balas]** - _prisijungimo /
      registracijos forma, mygtukai, perjungimo radiobuttonai_
- [x] Panaudoti sudėtingesni grafiniai elementai: lentelė, pasirinkimų sąrašas (su sugeneruotomis iš turimų duomenų
      reikšmėmis, o ne statinėmis) ir pan. - **[1 balas]** - _vartotojų, įmonių, paslaugų, rezervacijų, atsiliepimų,
      komentarų lentelės (TableView) su duomenimis iš DB, redaguojami langeliai, filtravimo ComboBox'ai, prižiūrėjų
      pasirinkimų sąrašas formoje_
- [x] Realizuota duomenų įvedimo kontrolė ir klaidų pranešimai - **[1 balas]** - _registracijos laukų validacija,
      klaidų pranešimai formoje, netinkamų redagavimų atmetimas su alertu_
- [x] CRUD funkcionalumas grafinėje vartotojo sąsajoje - **[2 balai]** - _Users: C (pridėjimo forma, registracija),
      R, U (redagavimas, blokavimas), D; Companies: C, R, U, D; Services: R, U (redagavimo forma), D (admin ir vadovas);
      Reservations: C (šunų/augintinių savininkas), R, U (būsenų mygtukai), D (admin); Reviews: C, R, U (savininkas ir
      admin); Pets: C, R, U, D; laiko intervalai, darbo laikai ir atostogų periodai: C, U, D (vadovo skyriai)_
