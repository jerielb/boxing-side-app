import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class GenerateData {
    // one field: quoted (with "" as an escaped quote) or plain, followed by a comma or end of line
    static final Pattern FIELD = Pattern.compile("(\"(?:[^\"]|\"\")*\"|[^,\"]*)(,|$)");

    public static void main(String[] args) throws Exception {
        Path csv = Path.of("src/main/resources/database/data/fight_night_roster.csv");
        StringBuilder sql = new StringBuilder("-- Generated from the CSV. Do not edit by hand.\nDELETE FROM BOXER;\n");
        List<String> lines = Files.readAllLines(csv);
        for (int n = 1; n < lines.size(); n++) {
            if (lines.get(n).isBlank()) continue;
            List<String> values = new ArrayList<>();
            Matcher m = FIELD.matcher(lines.get(n));
            int end = 0;
            while (m.find() && m.start() == end) {
                String v = m.group(1);
                if (v.startsWith("\"")) v = v.substring(1, v.length() - 1).replace("\"\"", "\"");
                values.add("'" + v.replace("'", "''") + "'");
                end = m.end();
                if (m.group(2).isEmpty()) break;
            }
            if (values.size() != 11 || end != lines.get(n).length())
                throw new IllegalArgumentException("Bad CSV row on line " + (n + 1));
            sql.append("INSERT INTO BOXER VALUES (").append(String.join(", ", values)).append(");\n");
        }
        Files.writeString(Path.of("src/main/resources/data.sql"), sql.toString());
    }
}
