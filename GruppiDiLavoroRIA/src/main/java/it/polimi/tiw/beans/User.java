package it.polimi.tiw.beans;

public class User {
	private String name;
	private String surname;
	private int id;
	private boolean isSelected;
	
	public User(String name, String surname, int id, boolean isSelected) {
		this.name = name;
		this.surname = surname;
		this.id = id;
		this.isSelected = isSelected;
	}
	
	

	public String getName() {
		return this.name;
	}
	
	public String getSurname() {
		return this.surname;
	}
	
	public int getId() {
		return this.id;
	}
	
	public boolean isSelected() {
		return this.isSelected;
	}
	
	public void setIsSelected(boolean bool) {
		this.isSelected = bool;
	}

}
