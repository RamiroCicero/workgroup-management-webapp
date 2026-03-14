package it.polimi.tiw.beans;

public class Group {
	private int group_id;
	private String title;
	private String date;
	private int duration;
	private int maxParticipants;
	private int minParticipants;
	private String creatorUsername;
	
	
	public Group(int group_id, String title, String date, int duration, int maxParticipants, int minParticipants,String creator_username) {
		this.creatorUsername = creator_username;
		this.group_id = group_id;
		this.title = title;
		this.date = date;
		this.duration = duration ;
		this.maxParticipants = maxParticipants;
		this.minParticipants = minParticipants;
	}
	
	public String getTitle() {
		return title;
	}
	public String getDate() {
		return date;
	}
	public int getDuration() {
		return duration;
	}
	public int getMaxParticipants() {
		return maxParticipants;
	}
	public int getMinParticipants() {
		return minParticipants;
	}

	public int getGroup_id() {
		return group_id;
	}
	
	public String getCreatorUsername() {
		return creatorUsername;
	}

	public void setCreatorUsername(String creatorUsername) {
		this.creatorUsername = creatorUsername;
	}

	

}
