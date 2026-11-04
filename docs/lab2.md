# Lab 2 - CRUD + duomenų bazė (checklist)

## Bendrieji reikalavimai

- [x] Turima GUI
- [x] Kiekvienai sukurtai klasei realizuoti backend CRUD funkcijas:
    - [x] **C - Create**: naujo objekto kūrimas / sudedamojo objekto pridėjimas
    - [x] **R - Read**: duomenų apie objektą gavimas
    - [x] **U - Update**: objekto duomenų atnaujinimas
    - [x] **D - Delete**: objekto šalinimas (ne objekto naikinimas, o jį sudarančių kitų objektų šalinimas)
      - *bendra klasė JpaRepository<T> suteikia save/findById/findAll/update/delete visiems 14 klasių
      repozitorijų (User, Pet, Company, Service, ServiceTimeSlot, WorkHours, Reservation, ServiceReport,
      ServicePhoto, Review, Message, Comment, Break, VacationPeriod)*
- [ ] Vartotojui leista valdyti (vykdyti CRUD) su **visais** sistemos objektais - *GUI CRUD atliktas: User, Pet,
      Company, Service, ServiceTimeSlot, WorkHours, VacationPeriod, Reservation, Review, ServiceReport, Comment,
      Message (bendras "Messages" skyrius pet owner, caretaker ir company manager rolėms);
      trūksta ServicePhoto skyriaus GUI (Break valdomas per darbo laiko formą)*

## Grafinės sąsajos papildymas duomenų bazės logika

- [x] Prisijungimas prie duomenų bazės ir atsijungimas nuo jos - **[1.25 balai]** - *JpaUtil.startDatabase() paleidžiant
      programą, JpaUtil.shutdown() išjungiant; klaidos alertas, jei DB nepasiekiama*
- [x] Duomenų gavimas iš duomenų bazės (tik pilno, tiek ir filtruoto, atrinkto) - **[1.25 balo]** - *findAll/findAllWithDetails
      užpildo visų skyrių lenteles (vartotojai, įmonės, paslaugos, rezervacijos, atsiliepimai, komentarai, augintiniai,
      laiko intervalai, grafikas, komentaro profilio dialogas); filtruota paieška per FilteredList lentelėse ir
      findBy... užklausos pagal rolę/įmonę*
- [x] Duomenų įrašymas į duomenų bazę - **[2.5 balo]** - *registracijos forma (BCrypt hash), vartotojų, įmonių,
      paslaugų, augintinių, laiko intervalų, darbo laiko, atostogų periodų, rezervacijų, atsiliepimų ir komentarų
      (įmonių/darbuotojų profiliuose, su atsakymais) kūrimo formos*
- [x] Duomenų šalinimas iš duomenų bazės - **[2.5 balo]** - *šalinimas GUI su patvirtinimo dialogu: vartotojai (admin),
      įmonės (admin), paslaugos (admin ir vadovas), rezervacijos (admin), augintiniai (savininkas), laiko intervalai,
      darbo laikas su pertraukomis (per darbo laiko formą - WorkHoursRepository šalina ir Break įrašus),
      atostogų periodai, darbuotojai (vadovas), komentarai (loginis šalinimas - savo šalina autorius,
      bet kokį - admin); per JpaRepository.delete() ar Comment.delete()*
- [x] Duomenų redagavimas duomenų bazėje - **[2.5 balo]** - *vartotojų, įmonių, paslaugų, augintinių, laiko intervalų,
      darbo laiko redagavimo formos; rezervacijų būsenų perėjimai (patvirtinimas, atmetimas, pradžia, užbaigimas,
      atšaukimas); atsiliepimų redagavimas (savininkas ir admin); komentarų redagavimas (autorius savo, admin bet kokį);
      visi išsaugomi per update()*

## Pastaba (taškų skaičiavimas)

> Norint gauti maksimalų taškų skaičių, CRUD turi būti įgyvendintas **visoms klasėms**.
>
> Pavyzdys: projekte yra 7 klasės, kūrimo funkcionalumas realizuotas 3 klasėms → gaunama 2,5 / 7 × 3 = **1,07 taško**.
