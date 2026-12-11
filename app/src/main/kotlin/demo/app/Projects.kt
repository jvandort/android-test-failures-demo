package demo.app

object Projects {
    fun canCreate(existing: Int): Boolean = existing < Plan.MAX_PROJECTS
}
