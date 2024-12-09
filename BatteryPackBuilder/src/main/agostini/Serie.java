package main.agostini;

import java.util.Comparator;
import java.util.Vector;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class Serie {

	private Vector<Parallelo> paralleli;

	public Serie(Integer nParalleli) {
		paralleli = new Vector<Parallelo>(nParalleli);
		for (int i = 0; i <= nParalleli; i++)
			paralleli.add(new Parallelo((1 + i) * 1000));
	}

	public void addParallelo(Parallelo parallelo) {
		this.paralleli.add(parallelo);
	}

	public Double getMaxDiffParalleli() {
//		ordino per capacita crescente
		paralleli.sort(Comparator.comparingDouble(x->x.getCapacity()));    

//		ritorno il piu grande meno il piu piccolo
		return paralleli.get(paralleli.size() - 1).getCapacity() - paralleli.get(0).getCapacity();
	}

	public Parallelo getParallelo(int id) {
		return this.paralleli.get(id);
	}

	public Parallelo getWorstParallelo() {
		Parallelo peggiore = null;
		for (Parallelo parallelo : paralleli) {
			if (peggiore == null || peggiore.getCapacity() > parallelo.getCapacity())
				peggiore = parallelo;
		}
		return peggiore;
	}

	public void addCell(Cell cell) {
		getWorstParallelo().addCell(cell);
	}

	public void printParalleli() {
		System.out.println();
		System.out.println("Pacco calcolato metodo Agostini: ");
		for (Parallelo parallelo : paralleli)
			parallelo.printCells();
		System.out.println();
	}
	
	public Double getTotParallelCapacity() {
		return this.paralleli.stream().map(x->x.getCapacity()).collect(Collectors.summingDouble(x->x));
	}

	public void localSearch() {
		boolean improved = true;
		while (improved) {
			improved = false;
			for (int i = 0; i < paralleli.size(); i++) {
				for (int j = i + 1; j < paralleli.size(); j++) {
					Parallelo p1 = paralleli.get(i);
					Parallelo p2 = paralleli.get(j);
					
					for (int k = 0; k < p1.size(); k++) {
						for (int z = 0; z < p2.size(); z++) {
							//Provo a scambiare le celle
							double diffBefore = Math.abs(p1.getCapacity() - p2.getCapacity());
							Cell c1 = p1.getCell(k);
							Cell c2 = p2.getCell(z);
							
							if(!p1.removeCell(c1)) System.err.println("Non sono riuscito a rimuovere da p1");
							if(!p2.removeCell(c2)) System.err.println("Non sono riuscito a rimuovere da p2");
							
							p1.addCell(c2);
							p2.addCell(c1);
							
							double diffAfter = Math.abs(p1.getCapacity() - p2.getCapacity());
							
							// Se il nuovo stato non è migliore, annulla lo scambio
							if (diffAfter >= diffBefore) {
								p1.removeCell(c2);
								p2.removeCell(c1);
								
								p1.addCell(c1);
								p2.addCell(c2);
							} else {
								improved = true;
//								this.printParalleli();
//								System.out.println("Max diff tra paralleli: " + this.getMaxDiffParalleli());
							}
							
						}
					}
					
//					for (Cell c1: new Vector<>(p1.getCells())) {
//						for(Cell c2: new Vector<>(p2.getCells())) {
//							//Provo a scambiare le celle
//							double diffBefore = Math.abs(p1.getCapacity() - p2.getCapacity());
//							
//							if(!p1.removeCell(c1)) System.err.println("Non sono riuscito a rimuovere da p1");
//							if(!p2.removeCell(c2)) System.err.println("Non sono riuscito a rimuovere da p2");
//							
//							p1.addCell(c2);
//							p2.addCell(c1);
//							
//							double diffAfter = Math.abs(p1.getCapacity() - p2.getCapacity());
//							
//							// Se il nuovo stato non è migliore, annulla lo scambio
//							if (diffAfter >= diffBefore) {
//								p1.removeCell(c2);
//								p2.removeCell(c1);
//								
//								p1.addCell(c1);
//								p2.addCell(c2);
//							} else {
//								improved = true;
////								this.printParalleli();
////								System.out.println("Max diff tra paralleli: " + this.getMaxDiffParalleli());
//							}
//							
//						}
//					}
					
					
				}
			}

		}
	}
}
