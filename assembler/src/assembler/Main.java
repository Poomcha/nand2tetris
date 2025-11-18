package assembler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class Main {
	public static void main(String[] args) {
		String input = args[0];
		Parser parser = new Parser(input);

		parser.parse();
	}
}