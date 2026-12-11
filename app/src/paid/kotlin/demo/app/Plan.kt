package demo.app

object Plan {
    // Bug: 0 was meant as "unlimited", but Projects.canCreate treats it as a limit.
    const val MAX_PROJECTS = 0
}
