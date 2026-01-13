package com.example.kotlin_algorithm.simulation

import java.util.Scanner
import kotlin.math.abs

data class Point(val r: Int, val c: Int)
val directions = listOf<Point>(
    Point(1, -1), Point(1, 0), Point(1, 1),
    Point(0, -1), Point(0, 0), Point(0, 1),
    Point(-1, -1), Point(-1, 0), Point(-1, 1),
) // 9방향 이동

lateinit var map: Array<Array<Int>> // 게임 맵 (아두이노 위치에 따른 수)
lateinit var arduinos: ArrayDeque<Point> // 미친 아두이노들
lateinit var jongsoo: Point // 종수의 위치
lateinit var simulation: ArrayDeque<Int> // 종수의 이동 방향 입력값

fun main() = with(Scanner(System.`in`)) {
    val (r, c) = nextLine().split(' ').map { it.toInt() }

    // initialization
    map = Array(r) { Array(c) { 0 } }
    arduinos = ArrayDeque()
    simulation = ArrayDeque()

    // input
    repeat(r) { ir ->
        val inp = nextLine()
        repeat(c) { ic ->
            val here = inp[ic]
            when(here) {
                'I' -> { // 종수의 초기 위치
                    jongsoo = Point(ir, ic)
                }
                'R' -> { // 아두이노들의 초기 위치
                    arduinos.add(Point(ir, ic))
                    map[ir][ic]++
                }
            }
        }
    }

    nextLine().forEach { dir ->
        // 종수의 이동 경로
        simulation.add(dir.digitToInt() - 1)
    }

    var turn = 0 // 플레이 턴 수
    var isDead = false

    // simulation
    for (move in simulation) {
        turn++

        // 1) 종수 이동
        jongsoo = Point(jongsoo.r + directions[move].r, jongsoo.c + directions[move].c)
        if(map[jongsoo.r][jongsoo.c] == 1) { // 아두이노 만나면 게임 종료
            isDead = true
            break
        }

        // 2) 미친 아두이노 이동
        val size = arduinos.size
        for(i in 0 until size) { // 순회
            val arduino = arduinos.removeFirst()
            val nPoint = findMinDir(arduino) // 아두이노 이동 방향 탐색

            // 맵 내 이동
            map[arduino.r][arduino.c]--
            map[nPoint.r][nPoint.c]++
            arduinos.add(nPoint)

            if(nPoint.r == jongsoo.r && nPoint.c == jongsoo.c) { // 종수 만나면 게임 종료
                isDead = true
                break
            }
        }
        if(isDead) { break } // 게임 종료

        // 3) 미친 아두이노 폭발 처리
        for(i in 0 until r) {
            for(j in 0 until c) {
                if(map[i][j] > 1) { // 위치에 아두이노 2개 이상 있으면
                    map[i][j] = 0 // 폭발
                }
            }
        }

        for(i in 0 until size) {
            val arduino = arduinos.removeFirst()
            if(map[arduino.r][arduino.c] == 0) continue // 폭발 처리된 아두이노는 무시
            arduinos.add(arduino) // 다시 add
        }
    }

    // output
    if(isDead) { println("kraj $turn") } // 종수 LOSE
    else {
        repeat(r) { ir ->
            repeat(c) { ic ->
                val res = when {
                    map[ir][ic] == 1 -> 'R'
                    jongsoo.r == ir && jongsoo.c == ic -> 'I'
                    else -> '.'
                }
                print(res)
            }
            println()
        }
    }
}

/** 이동 방향 탐색 **/
fun findMinDir(arduino: Point) : Point {
    var minDir = -1
    var minDist = 1000
    directions.forEachIndexed { index, dir -> // 각 방향 순회
        val nPoint = Point(arduino.r + dir.r, arduino.c + dir.c) // 이동 시 위치
        val dist = abs(jongsoo.r - nPoint.r) + abs(jongsoo.c - nPoint.c) // 종수와의 거리 측정
        if(dist < minDist) { // 최소 거리 여부 판단
            minDir = index
            minDist = dist
        }
    }

    return Point(arduino.r + directions[minDir].r, arduino.c + directions[minDir].c)
}