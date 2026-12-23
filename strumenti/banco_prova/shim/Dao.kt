package it.androcalcio.data
interface AndrocalcioDao{suspend fun stato(c:String):String?;suspend fun setStato(s:Stato);suspend fun insertTeams(t:List<Team>):List<Long>;suspend fun insertPlayers(t:List<Player>);suspend fun updateTeams(t:List<Team>)}
