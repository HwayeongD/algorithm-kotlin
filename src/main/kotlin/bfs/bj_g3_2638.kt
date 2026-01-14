package com.example.kotlin_algorithm.bfs

import java.util.ArrayDeque
import java.util.Scanner

data class Point(val r: Int, val c: Int)
val directions = listOf<Point>(
    Point(-1, 0), Point(1, 0),
    Point(0, -1), Point(0, 1),
) // 4방향

lateinit var map: Array<Array<Int>> // 격자 지도
lateinit var cheese: ArrayDeque<Point> // 치즈 조각의 위치
lateinit var queue: ArrayDeque<Point> // BFS 탐색용 Queue
var n = 0; var m = 0 // 격자 크기

fun main() = with(Scanner(System.`in`)) {
    val (x, y) = nextLine().split(' ').map { it.toInt() }
    n = x; m = y

    // initialization
    cheese = ArrayDeque()
    queue = ArrayDeque()
    var count = 0 // 치즈 조각의 수
    var hours = 0 // 소요 시간

    // input
    repeat(n) { nn ->
        repeat(m) { mm ->
            val inp = nextInt()
            if(inp == 1) { // 치즈 조각
                cheese.add(Point(nn, mm))
                count++
            }
        }
    }

    // simulation
    while(count > 0) {
        // 1) 치즈 현황 파악
        findCurrentMap()

        // 2) 녹을 치즈 탐색
        val sz = cheese.size
        for(i in 0 until sz) {
            val curr = cheese.removeFirst()

            var side = 0
            // 각 치즈 조각의 4방향을 탐색
            directions.forEach { dir ->
                val next = Point(curr.r + dir.r, curr.c + dir.c)
                if(!isInBound(next.r, next.c)) return@forEach // 격자 밖은 무시
                if(map[next.r][next.c] == 0) side++ // 주변이 빈칸이라면 count
            }

            if(side >= 2) { // 외부라면 녹음
                count--
            } else { // 내부라면 보존
                cheese.add(curr)
            }
        }

        // 3) 시간 소요 계산
        hours++
    }

    // output
    println(hours)
}

/** 치즈 현황 판단
 * 2: 치즈 내부
 * 1: 치즈
 * 0: 치즈 외부
 * **/
fun findCurrentMap() {
    // 1) 전체를 2로 초기화
    map = Array(n) { Array(m) { 2 } }

    // 2) 치즈 조각 위치는 1로 갱신
    val sz = cheese.size
    for(i in 0 until sz) {
        val point = cheese.removeFirst()
        map[point.r][point.c] = 1
        cheese.add(point)
    }

    // 3) 전체 격자의 사이드에서 시작하여 치즈 외부 탐색 -> 0으로 갱신
    for(i in 0 until n) {
        if(!(i == 0 || i == n - 1)) continue
        for(j in 0 until m) {
            if(!(j == 0 || j == m - 1)) continue

            if(map[i][j] == 2) {
                // 치즈 외부 탐색 시작
                bfs(i, j)
            }
        }
    }
}

/** BFS 탐색 **/
fun bfs(i: Int, j: Int) {
    // 시작점 (i, j)
    queue.add(Point(i, j))

    while(queue.isNotEmpty()) {
        val curr = queue.removeFirst()

        // 4방향 탐색
        directions.forEach { dir ->
            val next = Point(curr.r + dir.r, curr.c + dir.c)
            if(!isInBound(next.r, next.c)) return@forEach // 격자 밖은 무시
            if(map[next.r][next.c] != 2) return@forEach // 치즈, 외부는 무시

            // 치즈 외부에 추가
            queue.add(next)
            map[next.r][next.c] = 0
        }
    }
}

/** 격자 내부 판단 **/
fun isInBound(nr: Int, nc: Int): Boolean {
    return when {
        nr < 0 -> false
        nc < 0 -> false
        nr >= n -> false
        nc >= m -> false
        else -> true
    }
}