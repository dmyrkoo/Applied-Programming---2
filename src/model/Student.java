// Student.java
package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Клас Student описує основні властивості студента.
 * Використовується для інкапсуляції даних про одного студента.
 */
public class Student {
    /** Ідентифікатор студента. */
    private int id;
    /** Прізвище. */
    private String prizvyshche;
    /** Ім'я. */
    private String imya;
    /** По батькові. */
    private String pobatkovi;
    /** Дата народження. */
    private LocalDate dataNarodzhennya;
    /** Факультет. */
    private String fakultet;
    /** Група. */
    private String hrupa;
    /** Телефон. */
    private String telefon;

    /** Форматер для дати для запису у файл (YYYY-MM-DD). */
    private static final DateTimeFormatter FILE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Конструктор для створення об'єкта студента.
     * @param id ідентифікатор
     * @param prizvyshche прізвище
     * @param imya ім'я
     * @param pobatkovi по батькові
     * @param dataNarodzhennya дата народження
     * @param fakultet факультет
     * @param hrupa група
     * @param telefon телефон
     */
    public Student(int id, String prizvyshche, String imya, String pobatkovi,
                   LocalDate dataNarodzhennya, String fakultet, String hrupa, String telefon) {
        this.id = id;
        this.prizvyshche = prizvyshche;
        this.imya = imya;
        this.pobatkovi = pobatkovi;
        this.dataNarodzhennya = dataNarodzhennya;
        this.fakultet = fakultet;
        this.hrupa = hrupa;
        this.telefon = telefon;
    }

    // --- Методи getValue() (Гетери) ---

    /**
     * Повертає ідентифікатор студента.
     * @return ідентифікатор студента
     */
    public int getId() { return id; }

    /**
     * Повертає прізвище студента.
     * @return прізвище
     */
    public String getPrizvyshche() { return prizvyshche; }

    /**
     * Повертає ім'я студента.
     * @return ім'я
     */
    public String getImya() { return imya; }

    /**
     * Повертає по батькові студента.
     * @return по батькові
     */
    public String getPobatkovi() { return pobatkovi; }

    /**
     * Повертає дату народження студента.
     * @return дата народження
     */
    public LocalDate getDataNarodzhennya() { return dataNarodzhennya; }

    /**
     * Повертає факультет студента.
     * @return факультет
     */
    public String getFakultet() { return fakultet; }

    /**
     * Повертає групу студента.
     * @return група
     */
    public String getHrupa() { return hrupa; }

    /**
     * Повертає телефон студента.
     * @return телефон
     */
    public String getTelefon() { return telefon; }


    // --- Методи setValue() (Сетери) ---

    /**
     * Встановлює нове прізвище студента.
     * @param prizvyshche нове прізвище
     */
    public void setPrizvyshche(String prizvyshche) { this.prizvyshche = prizvyshche; }

    /**
     * Встановлює нове ім'я студента.
     * @param imya нове ім'я
     */
    public void setImya(String imya) { this.imya = imya; }

    /**
     * Встановлює нове по батькові студента.
     * @param pobatkovi нове по батькові
     */
    public void setPobatkovi(String pobatkovi) { this.pobatkovi = pobatkovi; }

    /**
     * Встановлює нову дату народження студента.
     * @param dataNarodzhennya нова дата народження
     */
    public void setDataNarodzhennya(LocalDate dataNarodzhennya) { this.dataNarodzhennya = dataNarodzhennya; }

    /**
     * Встановлює новий факультет студента.
     * @param fakultet новий факультет
     */
    public void setFakultet(String fakultet) { this.fakultet = fakultet; }

    /**
     * Встановлює нову групу студента.
     * @param hrupa нова група
     */
    public void setHrupa(String hrupa) { this.hrupa = hrupa; }

    /**
     * Встановлює новий телефон студента.
     * @param telefon новий телефон
     */
    public void setTelefon(String telefon) { this.telefon = telefon; }


    /**
     * Повертає строкове представлення студента (для виведення в консоль).
     * @return інформація про студента у зручному форматі
     */
    @Override
    public String toString() {
        return String.format("ID: %d | %s %s %s | %s | Факультет: %s | Група: %s | Телефон: %s",
                id, prizvyshche, imya, pobatkovi,
                dataNarodzhennya != null ? dataNarodzhennya.toString() : "",
                fakultet, hrupa, telefon);
    }

    // --- Методи для роботи з файлами ---

    /**
     * Перетворює об'єкт Student у рядок для запису у файл (CSV-подібний формат).
     * @return строкове представлення для файлу (ID;Прізвище;...)
     */
    public String toFileString() {
        return id + ";" +
                prizvyshche + ";" +
                imya + ";" +
                pobatkovi + ";" +
                (dataNarodzhennya != null ? dataNarodzhennya.format(FILE_DATE_FORMATTER) : "") + ";" +
                fakultet + ";" +
                hrupa + ";" +
                telefon;
    }

    /**
     * Створює об'єкт Student з рядка, прочитаного з файлу.
     * @param line рядок із файлу
     * @return новий об'єкт Student або null у разі помилки
     */
    public static Student fromFileString(String line) {
        try {
            // Розбиття рядка на 8 частин
            String[] parts = line.split(";");
            if (parts.length != 8) return null;
            // Отримання та Парсинг ID. Перетворення рядка parts[0] на ціле число.
            int id = Integer.parseInt(parts[0]);

            LocalDate dataNarodzhennya = null;

            if (!parts[4].isEmpty()) { // Перевірка наявності даних дати (parts[4]).
                // Перетворення рядка дати на об'єкт LocalDate з використанням FILE_DATE_FORMATTER.
                dataNarodzhennya = LocalDate.parse(parts[4], FILE_DATE_FORMATTER);
            }

            return new Student(
                    id, parts[1], parts[2], parts[3], dataNarodzhennya, parts[5], parts[6], parts[7]
            );
        } catch (Exception e) {
            // Ігноруємо або логуємо помилку парсингу рядка
            return null;
        }
    }
}