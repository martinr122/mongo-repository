package sk.upjs.nosql.mongorepository.student;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Document("student")
public class Student {
    @Id
    private Long id;
    private String meno;
    private String priezvisko;
    private char kodPohlavie;
    private String skratkaAkadTitul;
    private List<Studium> studium = new ArrayList<>();

    public Student() {
    }

    public Student(nosql.aislike.entity.Student student) {
        this.id = student.getId();
        this.meno = student.getMeno();
        this.priezvisko = student.getPriezvisko();
        this.kodPohlavie = student.getKodpohlavie();
        this.skratkaAkadTitul = student.getSkratkaakadtitul();
        this.studium = student.getStudium().stream().map(Studium::new).toList();
    }

    public Long getId() {
        return id;
    }

    public String getMeno() {
        return meno;
    }

    public String getPriezvisko() {
        return priezvisko;
    }

    public List<Studium> getStudium() {
        return studium;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();
        result.append(id).append(" / ").append(skratkaAkadTitul).append(" / ").append(meno).append(" ").append(priezvisko).append(" / pohlavie: ").append(kodPohlavie);

        for (Studium item : studium) {
            result.append(System.lineSeparator()).append("   ").append(item);
        }

        return result.toString();
    }

    public static class Studium {
        private Long id;
        private String zaciatokStudia;
        private String koniecStudia;
        private StudijnyProgram studijnyProgram;

        public Studium() {
        }

        public Studium(nosql.aislike.entity.Studium studium) {
            this.id = studium.getId();
            this.zaciatokStudia = normalizeDate(studium.getZaciatokStudia());
            this.koniecStudia = normalizeDate(studium.getKoniecStudia());
            this.studijnyProgram = new StudijnyProgram(studium.getStudijnyProgram());
        }

        public String getZaciatokStudia() {
            return zaciatokStudia;
        }

        public String getKoniecStudia() {
            return koniecStudia;
        }

        public StudijnyProgram getStudijnyProgram() {
            return studijnyProgram;
        }

        @Override
        public String toString() {
            return zaciatokStudia + " - " + koniecStudia + " / " + studijnyProgram;
        }


        private String normalizeDate(String value) {
            if (value == null || value.isBlank()) {
                return value;
            }

            String trimmed = value.trim();
            try {
                return LocalDate.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE).toString();
            } catch (DateTimeParseException ignored) {
                return LocalDate.parse(trimmed, DateTimeFormatter.ofPattern("d.M.yyyy")).toString();
            }
        }
    }

    public static class StudijnyProgram {
        private Long id;
        private String skratka;
        private String popis;

        public StudijnyProgram() {
        }

        public StudijnyProgram(nosql.aislike.entity.StudijnyProgram program) {
            this.id = program.getId();
            this.skratka = program.getSkratka();
            this.popis = program.getPopis();
        }

        public String getSkratka() {
            return skratka;
        }

        @Override
        public String toString() {
            return skratka + " / " + popis;
        }
    }
}
