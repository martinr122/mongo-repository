package sk.upjs.nosql.mongorepository.student;

import nosql.aislike.DaoFactory;
import nosql.aislike.StudentDao;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StudentService {
    private final StudentDao studentDao = DaoFactory.INSTANCE.getStudentDao();
    private final StudentRepository studentRepository;
    private final MongoTemplate mongoTemplate;

    public StudentService(StudentRepository studentRepository, MongoTemplate mongoTemplate) {
        this.studentRepository = studentRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public void importAllFromDatasource() {
        List<Student> students = studentDao.getAll().stream().map(Student::new).toList();
        studentRepository.saveAll(students);
    }

    public Iterable<Student> findAll() {
        return studentRepository.findAll();
    }

    public List<StudentName> findNamesByAcademicTitle(String academicTitle) {
        return studentRepository.findBySkratkaAkadTitul(academicTitle);
    }

    public List<Student> findByStudyYearAndProgram(String year, String studyProgramCode) {
        return studentRepository.findByStudyYearAndProgram(year, studyProgramCode);
    }

    public void createStudyProgramIndex() {
        mongoTemplate.indexOps(Student.class).createIndex(new Index().on("studium.studijnyProgram.skratka", Sort.Direction.ASC).named("idx_studijny_program_skratka"));
    }

    public void dropStudyProgramIndex() {
        boolean exists = mongoTemplate.indexOps(Student.class).getIndexInfo().stream().map(IndexInfo::getName).anyMatch("idx_studijny_program_skratka"::equals);

        if (exists) {
            mongoTemplate.indexOps(Student.class).dropIndex("idx_studijny_program_skratka");
        }
    }

    public List<StudentsByYearAndProgram> countByYearAndProgram() {
        Map<String, StudentsByYearAndProgram> counts = new LinkedHashMap<>();

        for (Student student : studentRepository.findAll()) {
            for (Student.Studium studium : student.getStudium()) {
                LocalDate studyStart = LocalDate.parse(studium.getZaciatokStudia());
                LocalDate studyEnd = parseStudyEnd(studium.getKoniecStudia());
                String program = studium.getStudijnyProgram().getSkratka();

                for (int year = schoolYear(studyStart); year <= schoolYear(studyEnd); year++) {
                    if (overlapsSchoolYear(studyStart, studyEnd, year)) {
                        int finalYear = year;
                        String key = finalYear + "/" + program;
                        StudentsByYearAndProgram row = counts
                                .computeIfAbsent(key, ignored -> new StudentsByYearAndProgram(String.valueOf(finalYear), program, 0));
                        row.setCount(row.getCount() + 1);
                    }
                }
            }
        }

        return new ArrayList<>(counts.values()).stream().sorted(Comparator.comparing(StudentsByYearAndProgram::getYear)
                .thenComparing(StudentsByYearAndProgram::getProgram)).toList();
    }

    public void deleteAll() {
        studentRepository.deleteAll();
    }

    public long count() {
        return studentRepository.count();
    }

    private LocalDate parseStudyEnd(String studyEnd) {
        if (studyEnd == null || studyEnd.isBlank()) {
            return LocalDate.now();
        }
        return LocalDate.parse(studyEnd);
    }

    private int schoolYear(LocalDate date) {
        if (date.getMonthValue() >= 9) {
            return date.getYear();
        }
        return date.getYear() - 1;
    }

    private boolean overlapsSchoolYear(LocalDate studyStart, LocalDate studyEnd, int year) {
        LocalDate schoolYearStart = LocalDate.of(year, 9, 1);
        LocalDate schoolYearEnd = LocalDate.of(year + 1, 7, 1);
        return !studyStart.isAfter(schoolYearEnd) && !studyEnd.isBefore(schoolYearStart);
    }
}
