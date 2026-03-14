package beans;

import java.util.List;

public class HomeRecords {
	private List<Pair> groups;
	private List<Pair> myGroups;
	int id;
	
	
	public HomeRecords(List<Pair> groups, List<Pair> myGroups, int id) {
		super();
		this.groups = groups;
		this.myGroups = myGroups;;
		this.id = id;
	}
	public List<Pair> getGroups() {
		return groups;
	}
	public List<Pair> getMyGroups() {
		return myGroups;
	}
	
	public int getId() {
		return id;
	}
	
	
	

}
