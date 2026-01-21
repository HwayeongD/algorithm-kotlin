package com.example.kotlin_algorithm

import java.util.Scanner
import kotlin.math.min

lateinit var distances: Array<Array<Int>> // 각 행성 사이의 거리
lateinit var visited: Array<Int> // 각 행성 방문여부 (DFS용)
var n = 0
var ans = Int.MAX_VALUE // 최소 순회 거리

fun main() = with(Scanner(System.`in`)) {
    val (ni, k) = nextLine().split(' ').map { it.toInt() }
    n = ni

    // initialization
    distances = Array(n) { Array(n) { 0 } }
    visited = Array(n) { 0 }

    // input
    repeat(n) { i ->
        repeat(n) { j ->
            val inp = nextInt()
            distances[i][j] = inp
        }
    }

    // 1) 각 행성 사이의 최소 거리 구하기
    // Floyd-Warshall
    for(k in 0 until n) {
        for(i in 0 until n) {
            for(j in 0 until n) {
                distances[i][j] = min(distances[i][k] + distances[k][j], distances[i][j])
            }
        }
    }

    // 2) 시작점 k에서부터 모든 행성 순회하는 최소 거리 구하기
    // DFS
    visited[k] = 1
    dfs(k, 0, 1)

    // output
    println(ans)
}

/** DFS **/
fun dfs(start: Int, dist: Int, depth: Int){
    if(depth == n) { // 종료 조건 - n개의 행성 모두 방문
        ans = min(dist, ans) // 최소 거리 갱신
        return
    }

    for(i in 0 until n) {
        if(visited[i] == 1) continue // 이미 방문한 칸은 무시
        visited[i] = 1 // i행성 방문 처리
        dfs(i, dist + distances[start][i], depth + 1) // i행성 방문
        visited[i] = 0 // i행성 방문 처리 취소
    }
}