
Задача. Smart StatsView
Описание
На текущий момент наша Custom View принимает в качестве данных доли:

findViewById<StatsView>(R.id.stats).data = listOf(
0.25F,
0.25F,
0.25F,
0.25F,
)

Q: что мы хотим?

A: мы хотим, чтобы StatsView принимала на вход данные, по которым сама рассчитывала проценты:

findViewById<StatsView>(R.id.stats).data = listOf(
500F,
500F,
500F,
500F,
)


