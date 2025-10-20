// Main.java
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Collections;
import java.util.Random;
import model.Student;

/**
 * Головний клас програми, що керує списком студентів.
 * Забезпечує функціонал CRUD, пошук за критеріями, сортування та роботу з файлами.
 *
 * @author Дмитро Петрунів
 * @version 2.1
 */
public class Main {
    /** Шлях до файлу для зберігання даних студентів (CSV-подібний формат). */
    private static final Path DATA_FILE = Path.of("studenty.txt");
    /** Список об'єктів студентів. */
    private static List<Student> studenty = new ArrayList<>();
    /** Сканер для введення даних з консолі. */
    private static Scanner skaner = new Scanner(System.in);
    /** Лічильник для автоматичного присвоєння унікального ID. */
    private static int nastupnyyId = 1;
    /** Форматер для дати, використовується для консольного вводу/виводу (дд.мм.рррр). */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /**
     * Точка входу в програму.
     * Завантажує дані при запуску, обробляє аргументи командного рядка (преаргументи)
     * та відображає головне меню.
     *
     * @param args Аргументи командного рядка.
     */
    public static void main(String[] args) {
        zavantazhytyZFaylu(); // Завантаження даних на старті

        // --- Обробка Аргументів Командного Рядка ---
        if (args.length > 0) {
            String komanda = args[0].trim().toLowerCase();
            switch (komanda) {
                case "--generate":
                    System.out.println("Запуск: Команда --generate. Автоматична генерація 300 записів.");
                    generuvatyZapysy(300);
                    break;
                case "--save":
                    System.out.println("Запуск: Команда --save. Збереження поточних даних у файл.");
                    zberezhytyVFaylu();
                    break;
                case "--load":
                    System.out.println("Запуск: Команда --load. Дані вже завантажено при старті.");
                    break;
                default:
                    System.out.println("Невідома команда командного рядка: " + komanda);
            }
        }
        // -----------------------------------------------------------------

        // Головний цикл меню
        while (true) {
            System.out.println("\nМеню:");
            System.out.println("1. Додати студента");
            System.out.println("2. Показати всіх студентів");
            System.out.println("3. Редагувати студента");
            System.out.println("4. Видалити студента (за ID)");
            System.out.println("5. Пошук (за критеріями а, b, c)");
            System.out.println("6. Сортування (за Прізвищем / Роком)");
            System.out.println("7. Видалити ВСІ записи");
            System.out.println("8. Згенерувати 300 тестових записів");
            System.out.println("9. Зберегти дані у файл");
            System.out.println("0. Вийти (з автозбереженням)");
            System.out.print("Ваш вибір: ");
            String vybir = skaner.nextLine().trim();
            switch (vybir) {
                case "1": dodatyStudenta(); break;
                case "2": vyvestyStudentiv(); break;
                case "3": redahuvatyStudenta(); break;
                case "4": vydalytyStudenta(); break;
                case "5": pokazatyPoshukMenu(); break;
                case "6": pokazatySortuvannyaMenu(); break;
                case "7": vydalytyVsiZapysy(); break;
                case "8": generuvatyZapysy(300); break;
                case "9": zberezhytyVFaylu(); break;
                case "0":
                    zberezhytyVFaylu();
                    System.out.println("Дані збережено. Завершення роботи.");
                    return;
                default: System.out.println("Невірний вибір!");
            }
        }
    }

    /**
     * Зберігає поточний список студентів у файл.
     */
    private static void zberezhytyVFaylu() {
        try {
            List<String> lines = new ArrayList<>();
            for (Student s : studenty) {
                lines.add(s.toFileString());
            }
            Files.write(DATA_FILE, lines);
            System.out.println("Дані успішно збережено у файл: " + DATA_FILE.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Помилка при збереженні даних у файл: " + e.getMessage());
        }
    }

    /**
     * Завантажує список студентів із файлу.
     */
    private static void zavantazhytyZFaylu() {
        if (!Files.exists(DATA_FILE)) {
            System.out.println("Файл даних не знайдено. Починаємо з порожнього списку.");
            return;
        }
        try {
            List<String> lines = Files.readAllLines(DATA_FILE);
            studenty.clear();
            int maxId = 0;
            for (String line : lines) {
                Student s = Student.fromFileString(line);
                if (s != null) {
                    studenty.add(s);
                    if (s.getId() > maxId) maxId = s.getId();
                }
            }
            nastupnyyId = maxId + 1;
            System.out.println("Завантажено " + studenty.size() + " студентів із файлу.");
        } catch (IOException e) {
            System.out.println("Помилка при читанні даних з файлу: " + e.getMessage());
        }
    }

    /**
     * Додає нового студента до списку з інтерактивним введенням даних.
     */
    private static void dodatyStudenta() {
        System.out.print("Прізвище: ");
        String prizvyshche = skaner.nextLine().trim();
        System.out.print("Ім'я: ");
        String imya = skaner.nextLine().trim();
        System.out.print("По батькові: ");
        String pobatkovi = skaner.nextLine().trim();
        LocalDate dataNarodzhennya = null;
        while (dataNarodzhennya == null) {
            System.out.print("Дата народження (дд.мм.рррр): ");
            String dataStr = skaner.nextLine().trim();
            try {
                dataNarodzhennya = LocalDate.parse(dataStr, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println("Невірний формат!");
            }
        }
        System.out.print("Факультет: ");
        String fakultet = skaner.nextLine().trim();
        System.out.print("Група: ");
        String hrupa = skaner.nextLine().trim();
        System.out.print("Телефон: ");
        String telefon = skaner.nextLine().trim();
        Student s = new Student(nastupnyyId++, prizvyshche, imya, pobatkovi, dataNarodzhennya, fakultet, hrupa, telefon);
        studenty.add(s);
        System.out.println("Студента додано.");
    }

    /**
     * Виводить список всіх студентів у консоль.
     */
    private static void vyvestyStudentiv() {
        if (studenty.isEmpty()) {
            System.out.println("Список порожній.");
            return;
        }
        System.out.println("\n--- СПИСОК УСІХ СТУДЕНТІВ ---");
        for (Student s : studenty) {
            System.out.println(s);
        }
    }

    /**
     * Редагує дані існуючого студента за ID.
     * Запитує ID студента, знаходить його та дозволяє користувачу оновити кожне поле.
     * Якщо користувач залишає поле пустим (натискає Enter), дані не змінюються.
     */
    private static void redahuvatyStudenta() {
        System.out.print("Введіть ID студента для редагування: ");
        try {
            // 1. Спроба парсингу введеного ID (критично важливий try-catch)
            int id = Integer.parseInt(skaner.nextLine().trim());

            // 2. Пошук студента
            Student s = znaytyZaId(id);
            if (s == null) {
                System.out.println("Студента не знайдено.");
                return;
            }

            // 3. Послідовне редагування полів
            System.out.println("Редагування студента ID: " + id);

            System.out.print("Нове прізвище (Enter щоб залишити): ");
            String v = skaner.nextLine().trim();
            if (!v.isEmpty()) s.setPrizvyshche(v);

            System.out.print("Нове ім'я (Enter щоб залишити): ");
            v = skaner.nextLine().trim();
            if (!v.isEmpty()) s.setImya(v);

            System.out.print("Нове по батькові (Enter щоб залишити): ");
            v = skaner.nextLine().trim();
            if (!v.isEmpty()) s.setPobatkovi(v);

            System.out.print("Нова дата народження (дд.мм.рррр) (Enter щоб залишити): ");
            v = skaner.nextLine().trim();
            if (!v.isEmpty()) {
                try {
                    // Внутрішня обробка помилки формату дати
                    s.setDataNarodzhennya(LocalDate.parse(v, DATE_FORMATTER));
                } catch (DateTimeParseException e) {
                    System.out.println("Невірний формат дати! Дата не змінена.");
                }
            }

            System.out.print("Новий факультет (Enter щоб залишити): ");
            v = skaner.nextLine().trim();
            if (!v.isEmpty()) s.setFakultet(v);

            System.out.print("Нова група (Enter щоб залишити): ");
            v = skaner.nextLine().trim();
            if (!v.isEmpty()) s.setHrupa(v);

            System.out.print("Новий телефон (Enter щоб залишити): ");
            v = skaner.nextLine().trim();
            if (!v.isEmpty()) s.setTelefon(v);

            System.out.println("Дані оновлено.");

        } catch (NumberFormatException e) {
            // Обробка, якщо ID не є числом
            System.out.println("Помилка: ID має бути коректним цілим числом.");
        }
    }

    /**
     * Видаляє студента зі списку за ID.
     */
    private static void vydalytyStudenta() {
        System.out.print("Введіть ID студента для видалення: ");
        try {
            // Критично важливий try-catch для ID
            int id = Integer.parseInt(skaner.nextLine().trim());

            Student s = znaytyZaId(id);
            if (s == null) {
                System.out.println("Студента не знайдено.");
                return;
            }

            studenty.remove(s);
            System.out.println("Студента видалено.");

        } catch (NumberFormatException e) {
            System.out.println("Помилка: ID має бути коректним цілим числом.");
        }
    }

    /**
     * Пошук студента за ID.
     * @param id ідентифікатор студента
     * @return знайдений студент або null, якщо не знайдено
     */
    private static Student znaytyZaId(int id) {
        for (Student s : studenty) if (s.getId() == id) return s;
        return null;
    }

    /**
     * Видаляє всі записи студентів та скидає лічильник ID.
     */
    private static void vydalytyVsiZapysy() {
        System.out.print("Ви впевнені, що хочете видалити ВСІ " + studenty.size() + " записи? (y/n): ");
        String vybir = skaner.nextLine().trim().toLowerCase();
        if ("y".equals(vybir)) {
            studenty.clear();
            nastupnyyId = 1;
            System.out.println("Усі записи видалено.");
        } else {
            System.out.println("Видалення скасовано.");
        }
    }

    /**
     * Генерує задану кількість тестових записів студентів (для забезпечення 300+ записів).
     * @param kilkist кількість записів для генерації
     */
    private static void generuvatyZapysy(int kilkist) {
        String[] prizvyshcha = {"Іваненко", "Петренко", "Сидоренко", "Коваль", "Мельник", "Шевченко"};
        String[] imena = {"Олександр", "Марія", "Дмитро", "Юлія", "Андрій", "Тетяна"};
        String[] pobatkoviVariants = {"Олександрович", "Петрович", "Іванович", "Андрійович", "Володимирівна", "Сергіївна", "Миколаївна", "Юріївна"};
        String[] fakultety = {"ІКНІ", "ІГД", "ІММ", "ІЕЛ"};
        String[] hrupy = {"КН-11", "ПІ-22", "ЕК-33", "ОК-44"};
        Random random = new Random();

        int startId = nastupnyyId;
        for (int i = 0; i < kilkist; i++) {
            String p = prizvyshcha[random.nextInt(prizvyshcha.length)];
            String im = imena[random.nextInt(imena.length)];
            String pobatkoviGen = pobatkoviVariants[random.nextInt(pobatkoviVariants.length)]; // Вибираємо реалістичне По батькові
            String f = fakultety[random.nextInt(fakultety.length)];
            String h = hrupy[random.nextInt(hrupy.length)];

            // Генерація дати народження між 1995 та 2005 роками
            int year = random.nextInt(2005 - 1995 + 1) + 1995;
            int month = random.nextInt(12) + 1;
            int day = random.nextInt(28) + 1;
            LocalDate date = LocalDate.of(year, month, day);

            Student s = new Student(
                    // ВИКОРИСТОВУЄМО ЗГЕНЕРОВАНЕ ПО БАТЬКОВІ
                    nastupnyyId++, p, im, pobatkoviGen, date, f, h, "+380" + (100000000 + i)
            );
            studenty.add(s);
        }
        System.out.println("Згенеровано та додано " + kilkist + " нових студентів.");
    }

    /**
     * Відображає підменю пошуку за критеріями індивідуального завдання.
     */
    private static void pokazatyPoshukMenu() {
        if (studenty.isEmpty()) {
            System.out.println("Список порожній. Додайте студентів для пошуку.");
            return;
        }
        System.out.println("\n--- МЕНЮ ПОШУКУ (Оберіть цифру) ---");
        System.out.println("1. Критерій (а): Список студентів заданого факультету");
        System.out.println("2. Критерій (b): Список студентів, народжених після заданого року");
        System.out.println("3. Критерій (c): Список студентів навчальної групи");
        System.out.println("0. Повернутися в головне меню");

        System.out.print("Ваш вибір (1-3 або 0): ");
        String vybir = skaner.nextLine().trim();

        switch (vybir) {
            case "1": poshukZaFakultetom(); break;
            case "2": poshukZaRokomNarodzhennya(); break;
            case "3": poshukZaHrupoyu(); break;
            case "0": return; // Вихід
            default: System.out.println("Невірний вибір! Введіть цифру 1, 2, 3 або 0.");
        }
    }

    /**
     * (a) Виводить список студентів заданого факультету.
     */
    private static void poshukZaFakultetom() {
        System.out.print("Введіть назву факультету для пошуку: ");
        String poshukFakultet = skaner.nextLine().trim();

        List<Student> rezultat = new ArrayList<>();
        for (Student s : studenty) {
            if (s.getFakultet().equalsIgnoreCase(poshukFakultet)) {
                rezultat.add(s);
            }
        }
        vyvestyRezultatPoshuku(rezultat, "Студенти факультету '" + poshukFakultet + "':");
    }

    /**
     * (b) Виводить список студентів, які народились після заданого року.
     */
    private static void poshukZaRokomNarodzhennya() {
        try {
            System.out.print("Введіть рік (після якого народились): ");
            // Критично важливий try-catch для року
            int poshukRik = Integer.parseInt(skaner.nextLine().trim());

            List<Student> rezultat = new ArrayList<>();
            for (Student s : studenty) {
                if (s.getDataNarodzhennya() != null && s.getDataNarodzhennya().getYear() > poshukRik) {
                    rezultat.add(s);
                }
            }
            vyvestyRezultatPoshuku(rezultat, "Студенти, народжені після " + poshukRik + " року:");

        } catch (NumberFormatException e) {
            System.out.println("Помилка: Рік має бути коректним числом.");
        }
    }

    /**
     * (c) Виводить список студентів заданої навчальної групи.
     */
    private static void poshukZaHrupoyu() {
        System.out.print("Введіть назву групи для пошуку: ");
        String poshukHrupa = skaner.nextLine().trim();

        List<Student> rezultat = new ArrayList<>();
        for (Student s : studenty) {
            if (s.getHrupa().equalsIgnoreCase(poshukHrupa)) {
                rezultat.add(s);
            }
        }
        vyvestyRezultatPoshuku(rezultat, "Студенти групи '" + poshukHrupa + "':");
    }

    /**
     * Допоміжний метод для виведення результатів пошуку.
     * @param rezultat список знайдених студентів
     * @param zaholovok заголовок для виведення
     */
    private static void vyvestyRezultatPoshuku(List<Student> rezultat, String zaholovok) {
        System.out.println("\n--- " + zaholovok + " ---");
        if (rezultat.isEmpty()) {
            System.out.println("Студентів за вказаним критерієм не знайдено.");
        } else {
            System.out.println("Знайдено записів: " + rezultat.size());
            for (Student s : rezultat) {
                System.out.println(s);
            }
        }
    }

    /**
     * Відображає підменю сортування.
     */
    private static void pokazatySortuvannyaMenu() {
        if (studenty.isEmpty()) {
            System.out.println("Список порожній. Немає що сортувати.");
            return;
        }
        System.out.println("\n--- МЕНЮ СОРТУВАННЯ ---");
        System.out.println("1. Сортувати за Прізвищем (А-Я)");
        System.out.println("2. Сортувати за Роком народження (за зростанням)");
        System.out.print("Ваш вибір: ");
        String vybir = skaner.nextLine().trim();

        switch (vybir) {
            case "1": sortuvatyZaPrizvyshchem(); break;
            case "2": sortuvatyZaRokomNarodzhennya(); break;
            default: System.out.println("Невірний вибір!");
        }
    }

    /**
     * Сортує список за прізвищем (А-Я).
     */
    private static void sortuvatyZaPrizvyshchem() {
        // Викликаємо гетер getPrizvyshche() для обох студентів.
        // Метод compareToIgnoreCase() порівнює ці рядки, ігноруючи регістр, і повертає:
        // від'ємне число (якщо s1 йде перед s2), нуль (якщо рівні) або додатне число (якщо s1 йде після s2).
        Collections.sort(studenty, (s1, s2) -> s1.getPrizvyshche().compareToIgnoreCase(s2.getPrizvyshche()));
        System.out.println("Список відсортовано за Прізвищем (А-Я).");
        vyvestyStudentiv();
    }

    /**
     * Сортує список за роком народження (за зростанням).
     */
    private static void sortuvatyZaRokomNarodzhennya() {
        Collections.sort(studenty, (s1, s2) -> {
            // Викликаємо гетер дати, а потім метод getYear()
            // (з класу LocalDate) для отримання числового значення року народження обох студентів.
            int year1 = s1.getDataNarodzhennya().getYear();
            int year2 = s2.getDataNarodzhennya().getYear();
            // Використовую метод Integer.compare()
            // для порівняння двох цілих чисел. Це гарантує правильне сортування за числовим значенням:
            // від меншого року (старший студент) до більшого року (молодший студент).
            return Integer.compare(year1, year2);
        });
        System.out.println("Список відсортовано за Роком народження (за зростанням).");
        vyvestyStudentiv();
    }
}