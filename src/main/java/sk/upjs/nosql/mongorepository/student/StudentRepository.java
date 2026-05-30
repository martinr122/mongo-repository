package sk.upjs.nosql.mongorepository.student;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface StudentRepository extends CrudRepository<Student, Long> {
    List<StudentName> findBySkratkaAkadTitul(String skratkaAkadTitul);

    default List<Student> findByStudyYearAndProgram(String year, String studyProgramCode) {
        int startYear = Integer.parseInt(year);
        String schoolYearStart = startYear + "-09-01";
        String schoolYearEnd = (startYear + 1) + "-07-01";
        return findByStudyIntervalAndProgram(schoolYearStart, schoolYearEnd, studyProgramCode);
    }

    @Query("""
            {
              'studium': {
                '$elemMatch': {
                  'zaciatokStudia': { '$lte': ?1 },
                  '$or': [
                    { 'koniecStudia': { '$gte': ?0 } },
                    { 'koniecStudia': '' }
                  ],
                  'studijnyProgram.skratka': ?2
                }
              }
            }
            """)
    List<Student> findByStudyIntervalAndProgram(
            String schoolYearStart,
            String schoolYearEnd,
            String studyProgramCode
    );
}
