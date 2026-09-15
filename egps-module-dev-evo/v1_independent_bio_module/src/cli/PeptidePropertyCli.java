package cli;

import core.PeptidePropertyService;
import core.PropertyResult;

public final class PeptidePropertyCli {

    private PeptidePropertyCli() {
    }

    public static void main(String[] args) {
        if (args.length == 0 || contains(args, "--help")) {
            printUsage();
            return;
        }

        try {
            String algorithm = requireValue(args, "--algorithm");
            String sequence = requireValue(args, "--sequence");

            PeptidePropertyService service = PeptidePropertyService.createDefault();
            PropertyResult result = service.calculate(algorithm, sequence);
            System.out.println(result.formatDisplay());
        } catch (IllegalArgumentException ex) {
            System.err.println("Error: " + ex.getMessage());
            printUsage();
            System.exit(1);
        }
    }

    private static boolean contains(String[] args, String expected) {
        for (String arg : args) {
            if (expected.equals(arg)) {
                return true;
            }
        }
        return false;
    }

    private static String requireValue(String[] args, String flag) {
        for (int i = 0; i < args.length - 1; i++) {
            if (flag.equals(args[i])) {
                return args[i + 1];
            }
        }
        throw new IllegalArgumentException("Missing required flag: " + flag);
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  java -cp .\\out cli.PeptidePropertyCli --algorithm mw --sequence \"ACDE\"");
        System.out.println("  java -cp .\\out cli.PeptidePropertyCli --algorithm gravy --sequence \"VVVV\"");
        System.out.println("Supported algorithms: mw, gravy");
    }
}
