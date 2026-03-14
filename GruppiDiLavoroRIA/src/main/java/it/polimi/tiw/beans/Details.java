package it.polimi.tiw.beans;

import java.util.List;

public class Details {
	List<User> users;
	Group group;


	public Details(List<User> users, Group group) {
		super();
		this.users = users;
		this.group = group;
	}

	public List<User> getUsers() {
		return users;
	}

	public void setUsers(List<User> users) {
		this.users = users;
	}

	public Group getGroup() {
		return group;
	}

	public void setGroups(Group group) {
		this.group = group;
	}

	
}
