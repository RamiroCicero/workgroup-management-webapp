package it.polimi.tiw.beans;

import java.util.List;

public class HomeRecords {
	private List<Details> groups;
	private List<Details> myGroups;
	int id;
	
	
	public HomeRecords(List<Details> groups, List<Details> myGroups, int id) {
		super();
		this.groups = groups;
		this.myGroups = myGroups;;
		this.id = id;
	}
	public List<Details> getGroups() {
		return groups;
	}
	public List<Details> getMyGroups() {
		return myGroups;
	}
	
	public int getId() {
		return id;
	}
	
	
	

}
