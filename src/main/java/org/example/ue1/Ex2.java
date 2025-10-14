package org.example.ue1;
import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.zip.*;



public class Ex2 {



    public static void main(String[] args) {

        if (args.length != 2) {
            System.err.println("Usage: java ConvertUtf8ToIsoZip <input.txt> <output.zip>");
            System.exit(1);
        }

        Path inPath  = Paths.get(args[0]);
        Path outZip  = Paths.get(args[1]);

        // Basis-Checks
        if (!Files.exists(inPath) || !Files.isRegularFile(inPath) || !Files.isReadable(inPath)) {
            System.err.println("Fehler: Eingabedatei existiert nicht oder ist nicht lesbar: " + inPath);
            System.exit(2);
        }
        try {
            if (outZip.getParent() != null) Files.createDirectories(outZip.getParent());
        } catch (IOException e) {
            System.err.println("Fehler: Ausgabepfad kann nicht angelegt werden: " + outZip);
            System.exit(3);
        }

        // Name des ZIP-Eintrags (Dateiname in der ZIP)
        String baseName = inPath.getFileName().toString();
        String entryName = baseName.replaceAll("\\.txt$", "") + ".iso-8859-1.txt";

        // Zeichen in bytes
        CharsetEncoder isoEncoder = StandardCharsets.ISO_8859_1.newEncoder()
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .onMalformedInput(CodingErrorAction.REPORT);

        try (BufferedReader br = Files.newBufferedReader(inPath, StandardCharsets.UTF_8);

             //                  bytes ZIP-Komprimieren           puffern                  rohe bytes in die zip datei
             ZipOutputStream zos = new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(outZip)))) {

            //beginnt einen eintrag
            zos.putNextEntry(new ZipEntry(entryName));

            // Writer für ISO-8859-1 auf den Zip-Stream
            OutputStreamWriter osw = new OutputStreamWriter(zos, isoEncoder);
            BufferedWriter bw = new BufferedWriter(osw);

            String line;
            while ((line = br.readLine()) != null) {
                bw.write(line);
                bw.write("\r\n"); // CRLF erzwingen
            }

            bw.flush();          // alles raus
            zos.closeEntry();    // ZIP-Eintrag sauber beenden
            zos.finish();        // ZIP finalisieren (optional, close macht's auch)

            System.out.println("OK: " + inPath + " → (" + entryName + " in) " + outZip);

        } catch (CharacterCodingException e) {
            System.err.println("Fehler: Die Eingabedatei enthält Zeichen, die nicht in ISO-8859-1 darstellbar sind.\n" +
                    "Tipp: Entweder Zeichen ersetzen (REPLACE) oder andere Zieldkodierung wählen.");
            System.exit(4);
        } catch (IOException e) {
            System.err.println("I/O-Fehler: " + e.getMessage());
            System.exit(6);
        }
    }
}
