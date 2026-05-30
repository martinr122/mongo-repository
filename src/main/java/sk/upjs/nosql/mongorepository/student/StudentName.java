package sk.upjs.nosql.mongorepository.student;

public class StudentName {
    private String meno;
    private String priezvisko;
    private String skratkaAkadTitul;

    public StudentName() {
    }

    public String getMeno() {
        return meno;
    }

    public String getPriezvisko() {
        return priezvisko;
    }

    public String getSkratkaAkadTitul() {
        return skratkaAkadTitul;
    }

    @Override
    public String toString() {
        return skratkaAkadTitul + " " + meno + " " + priezvisko;
    }
}
