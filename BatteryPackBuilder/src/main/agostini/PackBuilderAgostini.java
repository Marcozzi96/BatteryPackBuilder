package main.agostini;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class PackBuilderAgostini {

	private static final Integer seriesCount = 5;

	public static void main(String[] args) {
		// Esempio di input: lista di celle
		List<Cell> cells = Arrays.asList(
				new Cell(10000, 15),
				new Cell(3050, 16),
				new Cell(3100, 14),
				new Cell(3003, 15),
				new Cell(3080, 30),
				new Cell(4055, 16),
				new Cell(3106, 14), 
				new Cell(3011, 15),
				new Cell(3016, 15), 
				new Cell(3050, 16), 
				new Cell(3500, 14)
		);
		System.out.println("Batterie inserite: " + cells.size());
		for (int i = 0; i < cells.size(); i++)
			cells.get(i).setId(i + 1);
		
		long startTime = System.nanoTime();
		
		Serie serie = new Serie(seriesCount);
		cells = cells.stream().sorted(Comparator.comparingDouble(x -> -x.getCapacity())).toList();

		for (Cell cell : cells)
			serie.addCell(cell);
		
		// Ottimizzazione per metodo Agostini
		serie.localSearch();
		System.out.println();
		System.out.println("Ottimizzazione metodo Agostini: ");
		serie.printParalleli();
		System.out.println("Max diff tra paralleli: " + serie.getMaxDiffParalleli());
		System.out.println("Capacita con tutti i paralleli in parallelo: " + serie.getTotParallelCapacity());

		
		
		long endTime = System.nanoTime();
		long timeElapsed = endTime - startTime;
		System.out.println("Execution time in milliseconds: " + timeElapsed / 1000000);

	}

}
