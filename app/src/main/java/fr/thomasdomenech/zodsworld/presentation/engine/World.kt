package fr.thomasdomenech.zodsworld.presentation.engine

import android.util.Log
import fr.thomasdomenech.zodsworld.presentation.model.Food
import fr.thomasdomenech.zodsworld.presentation.model.Zoid
import kotlin.collections.mutableListOf
import kotlin.random.Random

class World() {
    var width: Float = 0f
    var height: Float = 0f
    val zoids = mutableListOf<Zoid>()
    val foods = mutableListOf<Food>()

    fun spawnZoid(zoid: Zoid) {
        val groundTop = height / 3f
        val x =  Random.nextFloat() * width
        val y = groundTop + Random.nextFloat() * (height - groundTop)

        zoid.positionX = x.toInt()
        zoid.positionY = y.toInt()

        zoids.add(zoid)
    }

    fun spawnFood() {
        if (foods.size >= 20) return  // Limite max

        val groundTop = height / 3f
        val x = Random.nextFloat() * width
        val y = groundTop + Random.nextFloat() * (height - groundTop)

        foods.add(Food(positionX = x.toInt(), positionY = y.toInt()))
    }

    fun tick(tickcount: Int) {
        val zoidsToRemove = mutableListOf<Zoid>()

        for (z in zoids) {
            // action des zoid
            z.action(zoids, foods)
            z.age = z.age - 10
            Log.d("age", z.age.toString())

            if (z.age <= 0) {
                zoidsToRemove.add(z)
            }
        }

        zoids.removeAll(zoidsToRemove)

        // Ajout de nourriture tous les 20 ticks
        if (tickcount % 2 == 0) {
            spawnFood()
        }
    }

    fun init(width: Float, height: Float) {
        this.width = width
        this.height = height
    }
}