import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Objects;

public class Product {
    private String name;
    private String description;
    private final String ID;
    private double cost;

    public static final int NAME_LENGTH = 35;
    public static final int DESCRIPTION_LENGTH = 75;
    public static final int ID_LENGTH = 6;

    public static final int NAME_BYTES = NAME_LENGTH * 2;
    public static final int DESCRIPTION_BYTES = DESCRIPTION_LENGTH * 2;
    public static final int ID_BYTES = ID_LENGTH * 2;
    public static final int COST_BYTES = 8;

    public static final int RECORD_SIZE = NAME_BYTES + DESCRIPTION_BYTES + ID_BYTES + COST_BYTES;

    public Product(String name, String description, String ID, double cost) {
        this.name = name;
        this.description = description;
        this.ID = ID;
        this.cost = cost;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getID() {
        return ID;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public String toCSV() {
        return ID + "," + name + "," + description + "," + cost;
    }

    public String toJSON() {
        return "{\"ID\":\"" + ID + "\",\"name\":\"" + name + "\",\"description\":\"" + description + "\",\"cost\":" + cost + "}";
    }

    public String toXML() {
        return "<Product><ID>" + ID + "</ID><name>" + name + "</name><description>"
                + description + "</description><cost>" + cost + "</cost></Product>";
    }

    @Override
    public String toString() {
        return "ID: " + ID + "\n"
                + "Name: " + name + "\n"
                + "Description: " + description + "\n"
                + "Cost: $" + String.format("%.2f", cost);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product product)) return false;
        return Objects.equals(ID, product.ID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ID);
    }

    public static String fixedLengthString(String value, int length) {
        if (value == null) {
            value = "";
        }

        if (value.length() > length) {
            return value.substring(0, length);
        }

        StringBuilder sb = new StringBuilder(value);
        while (sb.length() < length) {
            sb.append(' ');
        }
        return sb.toString();
    }

    public void writeToFile(RandomAccessFile file) throws IOException {
        file.writeChars(fixedLengthString(name, NAME_LENGTH));
        file.writeChars(fixedLengthString(description, DESCRIPTION_LENGTH));
        file.writeChars(fixedLengthString(ID, ID_LENGTH));
        file.writeDouble(cost);
    }

    public static Product readFromFile(RandomAccessFile file) throws IOException {
        String name = readFixedString(file, NAME_LENGTH).trim();
        String description = readFixedString(file, DESCRIPTION_LENGTH).trim();
        String id = readFixedString(file, ID_LENGTH).trim();
        double cost = file.readDouble();

        return new Product(name, description, id, cost);
    }

    public static String readFixedString(RandomAccessFile file, int length) throws IOException {
        char[] chars = new char[length];
        for (int i = 0; i < length; i++) {
            chars[i] = file.readChar();
        }
        return new String(chars);
    }
}
