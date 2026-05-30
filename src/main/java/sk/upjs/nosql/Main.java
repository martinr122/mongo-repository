package sk.upjs.nosql;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import sk.upjs.nosql.mongorepository.student.StudentService;

@SpringBootApplication
public class Main {
    public static void main(String[] args) {
        try (ConfigurableApplicationContext context = SpringApplication.run(Main.class, args)) {
            StudentService studentService = context.getBean(StudentService.class);
            studentService.deleteAll();
            studentService.importAllFromDatasource();
            System.out.println("Importovani studenti: " + studentService.count());

            /*
            System.out.println("Vsetci studenti:");
            for (Student student : studentService.findAll()) {
                System.out.println(student);
            }
            */

            String title = "Mgr.";
            System.out.println("Studenti s akademickym titulom: " + title);
            studentService.findNamesByAcademicTitle(title)
                    .forEach(student -> System.out.println(student.getSkratkaAkadTitul() + " " + student.getMeno() + " " + student.getPriezvisko()));

            String year = "2000";
            String program = "CHm";
            System.out.println("Studenti podla skolskeho roka a studijneho programu:");
            studentService.findByStudyYearAndProgram(year, program)
                    .forEach(student -> System.out.println(student.getId() + " " + student.getMeno() + " " + student.getPriezvisko()));

            studentService.dropStudyProgramIndex();
            long start = System.nanoTime();
            studentService.findByStudyYearAndProgram(year, program);
            long beforeIndex = System.nanoTime() - start;

            studentService.createStudyProgramIndex();
            start = System.nanoTime();
            studentService.findByStudyYearAndProgram(year, program);
            long afterIndex = System.nanoTime() - start;

            System.out.println("Pred vytvorenim indexu: " + beforeIndex / 1000000 + " ms");
            System.out.println("Po vytvoreni indexu: " + afterIndex / 1000000 + " ms");

            System.out.println("Pocty studentov podla rokov a studijnych programov:");
            studentService.countByYearAndProgram()
                    .forEach(row -> System.out.println(row.getYear() + " " + row.getProgram() + " " + row.getCount()));
        }
    }
}
