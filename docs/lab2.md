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
- [ ] Vartotojui leista valdyti (vykdyti CRUD) su **visais** sistemos objektais - *GUI kol kas tik Users skyrius*

## Grafinės sąsajos papildymas duomenų bazės logika

- [x] Prisijungimas prie duomenų bazės ir atsijungimas nuo jos - **[1.25 balai]** - *JpaUtil.startDatabase() paleidžiant
      programą, JpaUtil.shutdown() išjungiant; klaidos alertas, jei DB nepasiekiama*
- [x] Duomenų gavimas iš duomenų bazės (tik pilno, tiek ir filtruoto, atrinkto) - **[1.25 balo]** - *findAll() užpildo
      vartotojų lentelę (pilnas), findByUsername() filtruotas paieškos metodas; kol kas tik User klasei*
- [x] Duomenų įrašymas į duomenų bazę - **[2.5 balo]** - *registracijos forma išsaugo naują vartotoją (BCrypt hash);
      kol kas tik User klasei*
- [ ] Duomenų šalinimas iš duomenų bazės - **[2.5 balo]** - *trūksta šalinimo GUI ir verslo taisyklių*
- [x] Duomenų redagavimas duomenų bazėje - **[2.5 balo]** - *vartotojų lentelės redagavimas (profilis, rolė, būsena)
      išsaugomas per update(); kol kas tik User klasei*

## Pastaba (taškų skaičiavimas)

> Norint gauti maksimalų taškų skaičių, CRUD turi būti įgyvendintas **visoms klasėms**.
>
> Pavyzdys: projekte yra 7 klasės, kūrimo funkcionalumas realizuotas 3 klasėms → gaunama 2,5 / 7 × 3 = **1,07 taško**.
