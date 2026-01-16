package com.example.kotlin_algorithm.graph

import java.util.Scanner

lateinit var connected: Array<ArrayDeque<Int>> // 각 도시별 연결 정보
lateinit var spots: Array<Int> // 여행 도시
lateinit var cities: Array<Int> // 각 도시의 그룹
lateinit var queue: ArrayDeque<Int> // BFS용 Queue

fun main() = with(Scanner(System.`in`)) {
    val n = nextInt()
    val m = nextInt()

    // initialization
    cities = Array(n + 1) { 0 }
    connected = Array(n + 1) { ArrayDeque() }
    spots = Array(m) { 0 }
    queue = ArrayDeque()

    // output
    repeat(n) { i ->
        repeat(n) { j ->
            val flag = nextInt()
            when(flag) {
                1 -> {
                    connected[i + 1].add(j + 1)
                    connected[j + 1].add(i + 1)
                }
            }
        }
    }

    repeat(m) { i ->
        val spot = nextInt()
        spots[i] = spot
    }

    // simulation
    var count = 0
    for(i in 1..n) {
        // 순회하며 각 도시의 연결 그룹 판단
        if(cities[i] == 0) {
            count++
            bfs(i, count)
        }
    }

    // check & output
    println(if(isAvailable()) "YES" else "NO")
}

/** BFS 탐색 **/
fun bfs(start: Int, num: Int) {
    // 탐색 시작 도시
    cities[start] = num
    queue.add(start)

    while(queue.isNotEmpty()) {
        val curr = queue.removeFirst()

        connected[curr].forEach { next ->
            if(cities[next] == num) return@forEach // 이미 찾은 도시는 무시

            cities[next] = num
            queue.add(next)
        }
    }
}

/** (결과) 모든 도시의 그룹 체크 **/
fun isAvailable() : Boolean {
    val city = cities[spots[0]] // 시작 도시를 기준점으로 설정

    spots.forEach { spot ->
        // 다른 그룹이 하나라도 존재하면 NO
        if(cities[spot] != city) return false
    }

    // 모든 도시의 그룹이 동일하면 YES
    return true
}