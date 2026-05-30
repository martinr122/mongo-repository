package sk.upjs.nosql.mongorepository.student;

public class StudentsByYearAndProgram {
    private String year;
    private String program;
    private long count;

    public StudentsByYearAndProgram(String year, String program, long count) {
        this.year = year;
        this.program = program;
        this.count = count;
    }

    public String getYear() {
        return year;
    }

    public String getProgram() {
        return program;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return year + " " + program + " " + count;
    }
}
