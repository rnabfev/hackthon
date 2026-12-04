package schedular;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;


public class Schedular {
	private Set <Game> games = new HashSet<Game>();
	private Set <Player> players = new HashSet<Player>();
	private Set <DaySchedule> days = new HashSet<DaySchedule>();
	private Map<Game,TreeSet<DaySchedule>> gameDayMap = new HashMap<Game,TreeSet<DaySchedule>>();
	private Map<Game,TreeSet<Player>> gamePlayerMap = new HashMap<Game,TreeSet<Player>>();
	private Map<String,DaySchedule> dayNameScheduleMap = new HashMap<String,DaySchedule>();

    
	public Map<String, DaySchedule> getDayNameScheduleMap() {
		return dayNameScheduleMap;
	}
	public void setDayNameScheduleMap(Map<String, DaySchedule> dayNameScheduleMap) {
		this.dayNameScheduleMap = dayNameScheduleMap;
	}
	public int getNumberGames(){
    	return games.size();
    }
    public int getNumberofPlayers(){
    	return players.size();
    }
    public int getNumberofDays(){
    	return days.size();
    }

	public String addGame(String name, int nop)throws GameAlreadyExistsException{
		Game g = new Game(name,nop);
		if(!games.add(g)){
			throw new GameAlreadyExistsException("Game already exists: " + name);
		}
		return "SUCCESS";
	}
	public String addSchedule(String dayName, String[] gameNames)throws PlayerAlreadyExistsException, InvalidGameException, DayAlreadyScheduledException{
		DaySchedule d = searchDay(dayName);
		if(d==null){
			d= new DaySchedule(dayName);
		}
		ArrayList<Game> dayGames = d.getGames();
		Set<Game> uniqueGames = new HashSet<Game>(dayGames);
		int originalnog = uniqueGames.size();
		ArrayList<Game> resolvedGames = new ArrayList<Game>();
		for(String game : gameNames){
			Game g = searchGame(game);
			if(g==null){
				throw new InvalidGameException(game+" does not exist ");
			}
			resolvedGames.add(g);
			uniqueGames.add(g);
		}
		if(originalnog==uniqueGames.size()){
			throw new DayAlreadyScheduledException("Day Already Scheduled");
		}
		dayGames.clear();
		dayGames.addAll(uniqueGames);
		d.setGames(dayGames);
		days.add(d);
		dayNameScheduleMap.put(dayName, d);
		for(Game g : resolvedGames){
			TreeSet<DaySchedule> daySchedules = gameDayMap.get(g);
			if(daySchedules==null){
				daySchedules = new TreeSet<DaySchedule>();
				gameDayMap.put(g, daySchedules);
			}
			daySchedules.add(d);
		}
		return "SUCCESS";
	}
	private DaySchedule searchDay(String dayName) {
		if(dayName == null){
			return null;
		}
		for(DaySchedule day : this.days){
			if(dayName.equals(day.getDayName())){
				return day;
			}
		}
		return null;
	}
	public String addPlayer(String name, String[] gameNames)throws PlayerAlreadyExistsException, InvalidGameException{
		Player probe = new Player(name);
		if(players.contains(probe)){
			throw new PlayerAlreadyExistsException("Player Already Exists");
		}
		ArrayList<Game> playerGames = new ArrayList<Game>();
		for(String game : gameNames){
			Game g = searchGame(game);
			if(g==null){
				throw new InvalidGameException(game+" does not exist ");
			}
			if(!playerGames.contains(g)){
				playerGames.add(g);
			}
		}
		Player p = new Player(name, playerGames);
		players.add(p);
		for(Game g : playerGames){
			TreeSet<Player> gamePlayers = gamePlayerMap.get(g);
			if(gamePlayers==null){
				gamePlayers = new TreeSet<Player>();
				gamePlayerMap.put(g, gamePlayers);
			}
			gamePlayers.add(p);
		}
		return "SUCCESS";
	}

	public Set<Game> getGames() {
		return games;
	}
	public void setGames(Set<Game> games) {
		this.games = games;
	}
	private Game searchGame(String name) {
		if(name == null){
			return null;
		}
		for(Game g : this.games){
			if(name.equals(g.getGameName()))
				return g;
		}
		return null;
	}
	public StringBuffer displayGamewiseSchedule(String gameName) {
		// TODO Auto-generated method stub
		StringBuffer sb = new StringBuffer();
		Game g = searchGame(gameName);
		if(g==null)
		{
			sb.append(gameName+" is not part of the Schedule.");
			return sb;
		}
		if(gameDayMap.containsKey(g))
		{
			sb.append(g+" is played on ");
			sb.append("\n\t"+"Days:"+gameDayMap.get(g));
		}
		else{
			sb.append(g+" is not scheduled on any day...");
		}

		if(gamePlayerMap.containsKey(g)){
			sb.append("\n"+g+" is played by ");
			sb.append("\n\t"+"Players:"+gamePlayerMap.get(g));
		}
		else{
			sb.append("\nNo player plays this game...");
		}
		return sb;
	}

	public StringBuffer displayPlayerwiseSchedule(String name){
		StringBuffer sb = new StringBuffer();
		
		if(!players.contains(new Player(name))){
			sb.append("No such Player exists ... ");
			return sb;
		}

		ArrayList<Player> players = new ArrayList<Player>(this.players);
        Player p = new Player(name,null);
		Collections.sort(players);
		int index = Collections.binarySearch(players,p);
		ArrayList<Game> games=players.get(index).getGames();
		Iterator<Game> it = games.iterator();

		sb.append(name+" plays ");
		while(it.hasNext()){
			Game g = it.next();
			TreeSet<DaySchedule> scheduledDays = gameDayMap.get(g);
			sb.append("\n\t "+g+" on "+(scheduledDays != null ? scheduledDays : "no scheduled days"));
		}
		return sb;
	}

	public StringBuffer displayDaywiseSchedule(String name){
		StringBuffer sb = new StringBuffer();
		DaySchedule day = new DaySchedule(name);
		if(!days.contains(day)){
			sb.append("No such day exists in the schedule...");
			return sb;
		}

		ArrayList<DaySchedule> days= new ArrayList<DaySchedule>(this.days);
		
		Collections.sort(days);
		int index = Collections.binarySearch(days, day);
		ArrayList<Game>games =days.get(index).getGames();
		Iterator<Game> it = games.iterator();

		sb.append("On "+name);
		while(it.hasNext()){
			Game g = it.next();
			TreeSet<Player> gamePlayers = gamePlayerMap.get(g);
			sb.append("\n\t"+g+" is played by "+(gamePlayers != null ? gamePlayers : "no players"));
		}
		return sb;
	}
}