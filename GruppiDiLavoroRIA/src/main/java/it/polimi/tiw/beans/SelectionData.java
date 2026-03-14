package it.polimi.tiw.beans;

import java.util.List;

public class SelectionData {
   private boolean minError, maxError;
   private int remaining, tooMuch,fails;
   private List<User> users;
public SelectionData() {
	super();
	
}
public boolean isMinError() {
	return minError;
}
public void setMinError(boolean minError) {
	this.minError = minError;
}
public boolean isMaxError() {
	return maxError;
}
public void setMaxError(boolean maxError) {
	this.maxError = maxError;
}
public int getRemaining() {
	return remaining;
}
public void setRemaining(int remaining) {
	this.remaining = remaining;
}
public int getTooMuch() {
	return tooMuch;
}
public void setTooMuch(int tooMuch) {
	this.tooMuch = tooMuch;
}
public int getFails() {
	return fails;
}
public void setFails(int fails) {
	this.fails = fails;
}
public List<User> getUsers() {
	return users;
}
public void setUsers(List<User> users) {
	this.users = users;
}



}
