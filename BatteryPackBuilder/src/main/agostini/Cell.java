package main.agostini;

public class Cell {
	protected double capacity; // Capacità in mAh
	protected double resistance; // Resistenza interna in mOhm
	protected int id;
    protected double mismatchFromAvg = 0.0;

	public Cell(double capacity, double resistance, int id) {
		this.capacity = capacity;
		this.resistance = resistance;
		this.id = id;
	}

	public Cell(double capacity, double resistance) {
		this.capacity = capacity;
		this.resistance = resistance;
	}

	@Override
	public String toString() {
//        return String.format("Cell[capacity=%.2fmAh, resistance=%.2fmOhm" + " ID: " + id + "]", capacity, resistance);
		return String.format("Cell(ID: " + id + ", capacity=%.2fmAh)", capacity, resistance);
	}

	public double getCapacity() {
		return capacity;
	}

	public void setCapacity(double capacity) {
		this.capacity = capacity;
	}

	public double getResistance() {
		return resistance;
	}

	public void setResistance(double resistance) {
		this.resistance = resistance;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		if (this.id == 0)
			this.id = id;
	}

	public void setDeviation(double mismatch) {
		mismatchFromAvg = mismatch;
	}
	public double getDeviation () {
		return mismatchFromAvg;
	}
}