package main.agostini;

import java.util.List;
import java.util.Vector;

public class Parallelo extends Cell {
	private Vector<Cell> cells;
	private Double packScore = null;
	
	public Parallelo(int id) {
		super(0, 0, id);
		this.cells = new Vector<Cell>();
	}

	public void addCell(Cell cell) {

		this.cells.add(cell);
		this.capacity += cell.getCapacity();
	}
	public void addCell(Cell cell, Boolean giorgio) {

		this.cells.add(cell);
		this.capacity += cell.getCapacity();
		if (this.packScore == null ) {
			this.packScore = cell.getDeviation();
		}else {
			this.packScore += cell.getDeviation();
		}
	}

	public boolean removeCell(int id) {
		for (int i = 0; i < cells.size(); i++) {
			if (cells.get(i).id == id) {
				this.capacity -= cells.get(i).getCapacity();
				cells.remove(i);
				return true;
			}
		}
		return false;
	}
	
	public boolean removeCell(Cell cell) {
		return removeCell(cell.getId());
	}

	public void printCells() {
		System.out.println("Parallelo n°" + id + ": " + cells + " Capacity: " + capacity);
	}
	
	public List<Cell> getCells(){
		return this.cells;
	}
	
	public int getNumerOfCells() {
		return this.cells.size();
	}
	
	public int size() {
		return this.cells.size();
	}
	
	public Cell getCell(int index) {
		return this.cells.get(index);
	}
	
	public int getQtaCells() {
		return this.cells.size();
	}


	public Double getPackScore() {
		return packScore;
	}

	public void setPackScore(Double packScore) {
		this.packScore = packScore;
	}
	

}
