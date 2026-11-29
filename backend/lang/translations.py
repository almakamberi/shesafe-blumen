"""
Source table for the admin and API translations.

Edit this table, then run `python lang/translations.py` from backend/ to rewrite
lang/sq.json, lang/mk.json and lang/bs.json. English is the key and needs no file.
bs is the shared Latin, ijekavian BCMS text; hr, sr_Latn and cnr read it
(see config/blumen.php). All three need a native-speaker check.

Tone: plain, calm, no blame. Data values (names, pseudonyms) are never translated.
"""
import json
import pathlib

# English: (Albanian, Macedonian (Cyrillic), BCMS)
T = {
    # Navigation and resource names
    'Community': ('Komuniteti', 'Заедница', 'Zajednica'),
    'Mentoring': ('Mentorimi', 'Менторство', 'Mentorstvo'),
    'Safety': ('Siguria', 'Безбедност', 'Sigurnost'),
    'user': ('përdoruese', 'корисничка', 'korisnica'),
    'users': ('përdoruese', 'кориснички', 'korisnice'),
    'circle': ('rreth', 'круг', 'krug'),
    'circles': ('rrathë', 'кругови', 'krugovi'),
    'mentor': ('mentor', 'ментор', 'mentor'),
    'mentors': ('mentorë', 'ментори', 'mentori'),
    'mentor session': ('seancë mentorimi', 'менторска сесија', 'mentorska sesija'),
    'mentor sessions': ('seanca mentorimi', 'менторски сесии', 'mentorske sesije'),
    'partner organisation': ('organizatë partnere', 'партнерска организација', 'partnerska organizacija'),
    'partner organisations': ('organizata partnere', 'партнерски организации', 'partnerske organizacije'),
    'alert': ('alarm', 'аларм', 'alarm'),
    'alerts': ('alarme', 'аларми', 'alarmi'),
    'Sessions': ('Seancat', 'Сесии', 'Sesije'),
    'Partners': ('Partnerët', 'Партнери', 'Partneri'),
    'Language': ('Gjuha', 'Јазик', 'Jezik'),

    # Statuses and types
    'Active': ('Aktiv', 'Активен', 'Aktivan'),
    'Ended': ('Përfunduar', 'Завршен', 'Završen'),
    'Expired': ('Skaduar', 'Истечен', 'Istekao'),
    'Volunteer': ('Vullnetar', 'Волонтер', 'Volonter'),
    'Professional': ('Profesionist', 'Професионалец', 'Profesionalac'),
    'Counselling': ('Këshillim', 'Советување', 'Savjetovanje'),
    'NGO': ('OJQ', 'НВО', 'NVO'),
    'Safety training': ('Trajnim për siguri', 'Обука за безбедност', 'Obuka o sigurnosti'),
    'Other': ('Tjetër', 'Друго', 'Drugo'),
    'Video': ('Video', 'Видео', 'Video'),
    'In person': ('Në person', 'Во живо', 'Uživo'),
    'Scheduled': ('E planifikuar', 'Закажана', 'Zakazana'),
    'Completed': ('E përfunduar', 'Завршена', 'Završena'),
    'Cancelled': ('E anuluar', 'Откажана', 'Otkazana'),
    'Did not happen': ('Nuk u mbajt', 'Не се одржа', 'Nije održana'),
    'Pending': ('Në pritje', 'Во чекање', 'Na čekanju'),
    'Approved': ('Miratuar', 'Одобрен', 'Odobren'),
    'Not approved': ('Nuk u miratua', 'Не е одобрен', 'Nije odobren'),

    # Dashboard
    'Mentors waiting for vetting': ('Mentorë që presin verifikimin', 'Ментори што чекаат проверка', 'Mentori koji čekaju provjeru'),
    'Review in Mentors': ('Shqyrtoji te Mentorët', 'Прегледајте во Ментори', 'Pregledajte u Mentorima'),
    'Nothing waiting': ('Asgjë në pritje', 'Ништо не чека', 'Ništa ne čeka'),
    'Sessions this week': ('Seancat këtë javë', 'Сесии оваа недела', 'Sesije ove sedmice'),
    'Active alerts': ('Alarme aktive', 'Активни аларми', 'Aktivni alarmi'),
    'Live now': ('Tani në zhvillim', 'Во тек', 'U toku'),
    'No live alerts': ('Asnjë alarm aktiv', 'Нема активни аларми', 'Nema aktivnih alarma'),
    'Opted-in helpers': ('Ndihmëse të regjistruara', 'Пријавени помагачки', 'Prijavljene pomagačice'),
    ':available receiving alerts, :paused paused': (':available marrin alarme, :paused të pezulluara', ':available примаат аларми, :paused паузирани', ':available prima alarme, :paused pauzirano'),

    # Mentor vetting
    'Waiting for vetting': ('Në pritje të verifikimit', 'Чекаат проверка', 'Čekaju provjeru'),
    'Approve': ('Mirato', 'Одобри', 'Odobri'),
    'Approve :name?': ('Të miratohet :name?', 'Да се одобри :name?', 'Odobriti: :name?'),
    'They can offer sessions in the app once approved.': ('Pasi të miratohet, mund të ofrojë seanca në aplikacion.', 'Откако ќе биде одобрен, може да нуди сесии во апликацијата.', 'Nakon odobrenja može nuditi sesije u aplikaciji.'),
    'Note for the team (optional)': ('Shënim për ekipin (opsional)', 'Белешка за тимот (по избор)', 'Napomena za tim (neobavezno)'),
    ':name is approved': (':name u miratua', 'Одобрено: :name', 'Odobreno: :name'),
    'Reject': ('Refuzo', 'Одбиј', 'Odbij'),
    'Reject :name?': ('Të refuzohet :name?', 'Да се одбие :name?', 'Odbiti: :name?'),
    'They will not be listed as a mentor. You can still approve them later.': ('Nuk do të shfaqet si mentor. Mund ta miratoni edhe më vonë.', 'Нема да биде наведен како ментор. Сè уште може да се одобри подоцна.', 'Neće biti na listi mentora. I dalje se može odobriti kasnije.'),
    'Reason, for the team': ('Arsyeja, për ekipin', 'Причина, за тимот', 'Razlog, za tim'),
    ':name is not approved': (':name nuk u miratua', 'Не е одобрено: :name', 'Nije odobreno: :name'),

    # Users
    'Profile': ('Profili', 'Профил', 'Profil'),
    'Name': ('Emri', 'Име', 'Ime'),
    'Email': ('Email', 'Е-пошта', 'E-pošta'),
    'Phone': ('Telefoni', 'Телефон', 'Telefon'),
    'Password': ('Fjalëkalimi', 'Лозинка', 'Lozinka'),
    'Leave empty to keep the current password.': ('Lëreni bosh për të mbajtur fjalëkalimin aktual.', 'Оставете празно за да ја задржите сегашната лозинка.', 'Ostavite prazno da zadržite trenutnu lozinku.'),
    'Helper settings': ('Cilësimet e ndihmëses', 'Поставки за помагачка', 'Postavke pomagačice'),
    'She controls these in the app. Change them here only if she asks the team to.': ('Këto i kontrollon ajo në aplikacion. Ndryshojini këtu vetëm nëse ajo ia kërkon ekipit.', 'Таа ги контролира во апликацијата. Сменете ги тука само ако таа го побара тоа од тимот.', 'Ona ovim upravlja u aplikaciji. Mijenjajte ovdje samo ako ona to zatraži od tima.'),
    'Helper': ('Ndihmëse', 'Помагачка', 'Pomagačica'),
    'Receives nearby alerts.': ('Merr alarme nga afër.', 'Прима аларми од блиску.', 'Prima obližnje alarme.'),
    'Paused': ('Pezulluar', 'Паузирано', 'Pauzirano'),
    'Alerts are paused for now.': ('Alarmet janë pezulluar për momentin.', 'Алармите се паузирани засега.', 'Alarmi su zasad pauzirani.'),
    'Circles': ('Rrathët', 'Кругови', 'Krugovi'),
    'Joined': ('Anëtarësuar', 'Приклучена', 'Pridružena'),

    # Circles
    'Circle': ('Rrethi', 'Круг', 'Krug'),
    'Owner': ('Pronarja', 'Сопственичка', 'Vlasnica'),
    'Description': ('Përshkrimi', 'Опис', 'Opis'),
    'Members': ('Anëtaret', 'Членки', 'Članice'),
    'Members choose to join and can leave at any time from the app.': ('Anëtaret zgjedhin vetë të bashkohen dhe mund të largohen në çdo kohë nga aplikacioni.', 'Членките сами избираат да се приклучат и можат да заминат во секое време од апликацијата.', 'Članice same biraju da se pridruže i mogu izaći u bilo kojem trenutku iz aplikacije.'),
    'Created': ('Krijuar', 'Создаден', 'Napravljen'),

    # Mentors
    'Mentor': ('Mentori', 'Ментор', 'Mentor'),
    'Type': ('Lloji', 'Тип', 'Vrsta'),
    'Partner organisation': ('Organizata partnere', 'Партнерска организација', 'Partnerska organizacija'),
    'Focus area': ('Fusha e fokusit', 'Област на фокус', 'Područje fokusa'),
    'Bio': ('Biografia', 'Биографија', 'Biografija'),
    'Vetting': ('Verifikimi', 'Проверка', 'Provjera'),
    'Status': ('Statusi', 'Статус', 'Status'),
    'Decided': ('Vendosur', 'Одлучено', 'Odlučeno'),
    'Not yet': ('Ende jo', 'Сè уште не', 'Još ne'),
    'By': ('Nga', 'Од', 'Odlučio/la'),
    'Note': ('Shënim', 'Белешка', 'Napomena'),
    'Partner': ('Partneri', 'Партнер', 'Partner'),
    'Applied': ('Aplikuar', 'Пријавен', 'Prijava'),
    'All': ('Të gjithë', 'Сите', 'Svi'),

    # Sessions
    'Session': ('Seanca', 'Сесија', 'Sesija'),
    'User': ('Përdoruesja', 'Корисничка', 'Korisnica'),
    'Only approved mentors are listed.': ('Shfaqen vetëm mentorët e miratuar.', 'Прикажани се само одобрени ментори.', 'Prikazani su samo odobreni mentori.'),
    'Starts': ('Fillon', 'Почнува', 'Počinje'),
    'Duration': ('Kohëzgjatja', 'Траење', 'Trajanje'),
    'min': ('min', 'мин', 'min'),
    'Mode': ('Mënyra', 'Начин', 'Način'),
    'Notes': ('Shënime', 'Белешки', 'Bilješke'),
    'This week': ('Këtë javë', 'Оваа недела', 'Ove sedmice'),

    # Partners
    'Organisation': ('Organizata', 'Организација', 'Organizacija'),
    'Contact email': ('Email-i i kontaktit', 'Е-пошта за контакт', 'E-pošta za kontakt'),
    'Website': ('Faqja e internetit', 'Веб-страница', 'Web stranica'),
    'Active partner': ('Partner aktiv', 'Активен партнер', 'Aktivan partner'),
    'Contact': ('Kontakti', 'Контакт', 'Kontakt'),
    'Mentors': ('Mentorët', 'Ментори', 'Mentori'),

    # Alerts
    ':count active': (':count aktive', ':count активни', 'Aktivno: :count'),
    'Alert': ('Alarmi', 'Аларм', 'Alarm'),
    'Alert ID': ('ID e alarmit', 'ID на аларм', 'ID alarma'),
    'Sender pseudonym': ('Pseudonimi i dërgueses', 'Псевдоним на испраќачката', 'Pseudonim pošiljateljice'),
    'Started': ('Filloi', 'Започнат', 'Započet'),
    'Still active': ('Ende aktiv', 'Сè уште активен', 'Još aktivan'),
    'Phones reached': ('Telefona të arritur', 'Досегнати телефони', 'Dosegnuti telefoni'),
    'Responders': ('U përgjigjën', 'Одговорија', 'Odazvale su se'),
    'Location': ('Vendndodhja', 'Локација', 'Lokacija'),
    'Shared with nearby helpers while active. Not shown here.': ('Ndahet me ndihmëset afër sa është aktiv. Nuk shfaqet këtu.', 'Се споделува со блиските помагачки додека е активен. Не се прикажува тука.', 'Dijeli se s obližnjim pomagačicama dok je aktivan. Ovdje se ne prikazuje.'),
    'Deleted when the alert ended.': ('U fshi kur përfundoi alarmi.', 'Избришана кога заврши алармот.', 'Izbrisana kada je alarm završen.'),
    'Pseudonym': ('Pseudonimi', 'Псевдоним', 'Pseudonim'),
    'A read-only log. Senders appear only under a rotating pseudonym, and locations are deleted when an alert ends.': (
        'Regjistër vetëm për lexim. Dërgueset shfaqen vetëm me një pseudonim që ndryshon, dhe vendndodhjet fshihen kur përfundon alarmi.',
        'Дневник само за читање. Испраќачките се прикажуваат само под псевдоним што се менува, а локациите се бришат кога ќе заврши алармот.',
        'Evidencija samo za čitanje. Pošiljateljice se prikazuju samo pod pseudonimom koji se mijenja, a lokacije se brišu kada se alarm završi.',
    ),

    # API messages
    'Email or password is not right.': ('Email-i ose fjalëkalimi nuk është i saktë.', 'Е-поштата или лозинката не е точна.', 'E-pošta ili lozinka nije ispravna.'),
    'Only the phone that sent this alert can change it.': ('Vetëm telefoni që e dërgoi këtë alarm mund ta ndryshojë.', 'Само телефонот што го испрати овој аларм може да го промени.', 'Samo telefon koji je poslao ovaj alarm može ga promijeniti.'),
    'This alert has already ended.': ('Ky alarm ka përfunduar tashmë.', 'Овој аларм веќе заврши.', 'Ovaj alarm je već završen.'),
}

if __name__ == '__main__':
    here = pathlib.Path(__file__).parent
    # Laravel looks up JSON strings in the current locale only, so the shared BCMS
    # text is written once per BCMS locale. Edit the table, never the copies.
    files = {'sq': 0, 'mk': 1, 'bs': 2, 'hr': 2, 'sr_Latn': 2, 'cnr': 2}
    for locale, i in files.items():
        data = {en: values[i] for en, values in sorted(T.items(), key=lambda kv: kv[0].lower())}
        (here / f'{locale}.json').write_text(json.dumps(data, ensure_ascii=False, indent=4) + '\n', encoding='utf-8', newline='\n')
        print(f'lang/{locale}.json: {len(data)} strings')
