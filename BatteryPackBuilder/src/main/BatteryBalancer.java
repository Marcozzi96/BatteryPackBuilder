package main;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

import main.agostini.Cell;
import main.agostini.Serie;

public class BatteryBalancer {

	private static Double bestScore = Double.MAX_VALUE;

	private static Double tollerance = 100.0;

	private static int seriesCount = 4; // Numero di celle in serie
	private static int parallelCount = 3; // Numero di celle in parallelo

	private static Double mediaParallelo;
	
	private static Boolean calcoloCombinatorio = true;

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
				new Cell(3500, 14), 
				new Cell(3500, 14), 
				new Cell(3500, 14)
				);
		System.out.println("Batterie inserite: " + cells.size());
		for (int i = 0; i < cells.size(); i++)
			cells.get(i).setId(i + 1);

		mediaParallelo = calcolaMediaParallelo(cells, parallelCount);
		long startTime = System.nanoTime();
		List<List<Cell>> balancedPack = null;
		try {
			balancedPack = balancePack(cells, seriesCount, parallelCount);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		long endTime = System.nanoTime();

		long timeElapsed = endTime - startTime;

		System.out.println("Execution time in milliseconds: " + timeElapsed / 1000000);
		startTime = System.nanoTime();

		// metodo Agostini
		Serie serie = new Serie(parallelCount);
		cells = cells.stream().sorted(Comparator.comparingDouble(x -> -x.getCapacity())).toList();

		for (Cell cell : cells)
			serie.addCell(cell);
		
		System.out.println();
		System.out.println("Pacco calcolato metodo Agostini: ");
		serie.printParalleli();
		System.out.println("Max diff tra paralleli: " + serie.getMaxDiffParalleli());
		System.out.println("Capacita con tutti i paralleli in parallelo: " + serie.getTotParallelCapacity());

		// Ottimizzazione per metodo Agostini
		serie.localSearch();
		System.out.println();
		System.out.println("Ottimizzazione metodo Agostini: ");
		serie.printParalleli();
		System.out.println("Max diff tra paralleli: " + serie.getMaxDiffParalleli());
		System.out.println("Capacita con tutti i paralleli in parallelo: " + serie.getTotParallelCapacity());

		endTime = System.nanoTime();
		timeElapsed = endTime - startTime;

		System.out.println("Execution time in milliseconds: " + timeElapsed / 1000000);
		
		System.out.println("Batterie utilizzate: " + serie.getQtaCells());

	}

	private static Double calcolaMediaParallelo(List<Cell> cells, int p) {
		Double mediaCella = calcolaMediaCella(cells);

		return mediaCella * p;
	}

	private static Double calcolaMediaCella(List<Cell> cells) {

		Double somma = 0.0;

		for (Cell cell : cells) {
			somma += cell.getCapacity();
		}
		return somma / cells.size();
	}

	public static void printPack(List<List<Cell>> balancedPack) {
		// Stampa il risultato
		for (int i = 0; i < balancedPack.size(); i++) {
			Double cp = 0.0;
			Double rp = 0.0;
			for (Cell cell : balancedPack.get(i)) {
				cp += cell.getCapacity(); // capacita parallelo
				rp += cell.getResistance(); // resitenza parallelo
			}
			rp = rp / balancedPack.get(i).size();

			System.out.println("Serie " + (i + 1) + ": " + balancedPack.get(i) + " Tot Capacity: " + cp
					+ " Tot Resistance: " + rp);

		}
	}

	/**
	 * Bilancia le celle per un pacco batteria.
	 * 
	 * @param cells         Lista delle celle disponibili.
	 * @param seriesCount   Numero di celle in serie.
	 * @param parallelCount Numero di celle in parallelo.
	 * @return Lista delle serie bilanciate.
	 */
	public static List<List<Cell>> balancePack(List<Cell> cells, int seriesCount, int parallelCount) {
		// Ordina le celle per capacità (decrescente)
		cells.sort(Comparator.comparingDouble((Cell c) -> c.getCapacity()).reversed());

		// Crea una lista vuota per ogni serie
		List<List<Cell>> series = new ArrayList<>();
		for (int i = 0; i < seriesCount; i++) {
			series.add(new ArrayList<>());
		}

		// Distribuisci le celle in modo da bilanciare le capacità tra le serie
		for (int i = 0; i < cells.size(); i++) {
			series.get(i % seriesCount).add(cells.get(i));
		}

//		printPack(series);
//		System.out.println("Scarto massimo del pacco: " + calcolaScartoMassimoPacco(series));
		Double totParallelCapacity = series.stream()
				.map(x -> x.stream().collect(Collectors.summingDouble(y -> y.getCapacity())))
				.collect(Collectors.summingDouble(x -> x));
//
//		System.out.println("Capacita con tutti i paralleli in parallelo: " + totParallelCapacity);
//		System.out.println();

		// Ottimizza ulteriormente il bilanciamento (facoltativo)
		if(calcoloCombinatorio) {
			optimizeBalance(series);
			printPack(series);
			System.out.println("Scarto massimo del pacco: " + calcolaScartoMassimoPacco(series));
			totParallelCapacity = series.stream()
					.map(x -> x.stream().collect(Collectors.summingDouble(y -> y.getCapacity())))
					.collect(Collectors.summingDouble(x -> x));

			System.out.println("Capacita con tutti i paralleli in parallelo: " + totParallelCapacity);
			System.out.println();
		}
		
		return series;
	}

	public static Double calcolaScartoMassimoPacco(List<List<Cell>> series) {
		Double best = 0.0;
		List<Double> listaCapacitaParalleli = new ArrayList<Double>();

		for (List<Cell> parallelo : series) {
			Double capacitaParallelo = 0.0;
			for (Cell cell : parallelo) {
				capacitaParallelo += cell.getCapacity();
			}
			listaCapacitaParalleli.add(capacitaParallelo);
		}

		listaCapacitaParalleli = listaCapacitaParalleli.stream().sorted().toList();
		return Math.abs(listaCapacitaParalleli.get(0) - listaCapacitaParalleli.get(listaCapacitaParalleli.size() - 1));

	}

	public static void optimizeBalance(List<List<Cell>> series) {
		// Calcola tutte le possibili combinazioni di celle
		List<List<List<Cell>>> allCombinations = null;
		try {
			allCombinations = generateAllCombinations(series);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		// Cerca la combinazione che minimizza la differenza tra le capacità totali
		// delle serie
		List<List<Cell>> bestCombination = allCombinations.stream()
				.min(Comparator.comparingDouble(BatteryBalancer::calculateBalanceScore)).orElse(series);

		// Aggiorna le serie con la migliore combinazione trovata
		for (int i = 0; i < series.size(); i++) {
			series.get(i).clear();
			series.get(i).addAll(bestCombination.get(i));
		}
	}

	/**
	 * Genera tutte le possibili combinazioni delle celle tra le serie.
	 * 
	 * @param series Le serie iniziali.
	 * @return Una lista di combinazioni possibili.
	 */
	private static List<List<List<Cell>>> generateAllCombinations(List<List<Cell>> series) {
		// Trasforma la lista di serie in una lista di celle "piatta"
		List<Cell> allCells = series.stream().flatMap(List::stream).collect(Collectors.toList());

		// Genera tutte le possibili combinazioni delle celle
		List<List<List<Cell>>> combinations = new ArrayList<>();
		generateCombinations(allCells, new ArrayList<>(), combinations, 0, series.size());

		return combinations;
	}

	/**
	 * Genera ricorsivamente le combinazioni di celle.
	 * 
	 * @param allCells           Tutte le celle disponibili.
	 * @param currentCombination La combinazione corrente (parziale).
	 * @param combinations       La lista delle combinazioni generate.
	 * @param index              L'indice corrente delle celle.
	 * @param groupCount         Il numero di gruppi (serie).
	 */
	private static void generateCombinations(List<Cell> allCells, List<List<Cell>> currentCombination,
			List<List<List<Cell>>> combinations, int index, int groupCount) {
		if (index == allCells.size()) {
			// Quando tutte le celle sono assegnate, aggiungi la combinazione
			if (currentCombination.size() == groupCount) {
				Double currentScore = calculateBalanceScore(currentCombination);
				if (currentScore < bestScore) {
					combinations.add(currentCombination.stream().map(ArrayList::new) // Copia le liste per evitare
																						// conflitti
							.collect(Collectors.toList()));
					bestScore = currentScore;
				}

			}
			return;
		}
//        Double capacitaCorrente = 10000.0;
//        if(Math.abs(mediaParallelo - capacitaCorrente) > tollerance) {
//        	return;
//        }

//		if (index == 0) {
//
//		}

		// Assegna la cella corrente a ogni gruppo disponibile
		for (int i = 0; i < groupCount; i++) {

			if (currentCombination.size() <= i) {
				currentCombination.add(new ArrayList<>());
			}
			currentCombination.get(i).add(allCells.get(index));
			generateCombinations(allCells, currentCombination, combinations, index + 1, groupCount);
			currentCombination.get(i).remove(currentCombination.get(i).size() - 1);
//			Double capacitaCorrente = calcolaMediaParallelo(currentCombination.get(i), groupCount);
//			if (Math.abs(mediaParallelo - capacitaCorrente) > tollerance) {
//				return;
//			}
		}

	}

	/**
	 * Calcola lo "score" di bilanciamento di una combinazione, basato sulla
	 * differenza tra le capacità totali.
	 * 
	 * @param series La combinazione da valutare.
	 * @return Lo score, con valori più bassi che indicano un miglior bilanciamento.
	 */
	private static double calculateBalanceScore(List<List<Cell>> series) {
		List<Double> listaCapacita = series.stream().map(x->{
			return x.stream().map(y->y.getCapacity()).collect(Collectors.summingDouble(z->z));
		}).sorted().toList();
   

//		ritorno il piu grande meno il piu piccolo
		return listaCapacita.get(listaCapacita.size() - 1) - listaCapacita.get(0);
		
		
//		double[] capacities = series.stream().mapToDouble(s -> s.stream().mapToDouble(c -> c.getCapacity()).sum())
//				.toArray();
//
//		double average = Arrays.stream(capacities).average().orElse(0);
//
//		return Arrays.stream(capacities).map(cap -> Math.abs(cap - average)).sum();
	}
}
