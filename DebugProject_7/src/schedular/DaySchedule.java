package schedular;
import java.util.ArrayList;

public class DaySchedule implements Comparable<DaySchedule> {
	private String dayName;
	private ArrayList<Game> games = new ArrayList<Game>();
	@Override
	public int compareTo(DaySchedule schedule) {
		if (dayName == null && schedule.dayName == null) {
			return 0;
		}
		if (dayName == null) {
			return -1;
		}
		if (schedule.dayName == null) {
			return 1;
		}
		return dayName.compareTo(schedule.dayName);
	}

	@Override
	public int hashCode() {
		return dayName == null ? 0 : dayName.hashCode();
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof DaySchedule)) {
			return false;
		}
		DaySchedule other = (DaySchedule) o;
		return dayName == null ? other.dayName == null : dayName.equals(other.dayName);
	}
	DaySchedule(){
	}

	public DaySchedule(String dayName) {
		super();
		this.dayName = dayName;
	}

	public DaySchedule(String dayName, ArrayList<Game> games) {
		super();
		this.dayName = dayName;
		this.games = games;
	}

	public String getDayName() {
		return dayName;
	}

	public void setDayName(String dayName) {
		this.dayName = dayName;
	}

	public ArrayList<Game> getGames() {
		return games;
	}

	public void setGames(ArrayList<Game> games) {
		this.games = games;
	}
	
	public String toString(){
		return dayName;
	}
	
	

}
