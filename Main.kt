import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import kotlin.random.Random

class ThreadSumDemo(private val threadCount: Int) {
    
    private val canStop = Array(threadCount) { AtomicBoolean(false) }

    fun start() {

        for (i in 0 until threadCount) {
            val index = i
            thread {
                calculator(index)
            }
        }

        thread {
            stoper()
        }
    }

    private fun calculator(index: Int) {
        var sum = 0L
        var count = 0L
        val step = (index + 1).toLong()
        var current = 0L

        while (!canStop[index].get()) {
            sum += current
            current += step
            count++
        }

        println("[Thread ${index + 1}] Sum: $sum, Count: $count, Step: $step")
    }

    private fun stoper() {
        data class StopEvent(val id: Int, val delayMs: Int)

        val schedule = List(threadCount) { i ->
            val delay = (1..10).random() * 1000
            println("Initial plan: Thread ${i + 1} will stop at ${delay}ms")
            StopEvent(i, delay)
        }.sortedBy { it.delayMs }

        var elapsed = 0
        for (event in schedule) {
            val waitTime = event.delayMs - elapsed
            if (waitTime > 0) {
                Thread.sleep(waitTime.toLong())
            }

            canStop[event.id].set(true)
            elapsed += waitTime
            println("---> Manager sent permission to Thread ${event.id + 1} at ${event.delayMs}ms")
        }
    }
}

fun main() {
    val demo = ThreadSumDemo(4)
    demo.start()
}