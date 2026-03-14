package it.polimi.tiw.beans;

public class Pair {
	int id;
	String title;
	
	public Pair(int id,String title) {
		this.id = id;
		this.title = title;
	}
	
	public int getId() {
		return this.id;
	}
	
	public String getTitle() {
		return this.title;
	}

}
