package fr.thomasdomenech.zodsworld.presentation.model

import kotlin.math.sqrt
import kotlin.random.Random

data class Genes(
    val shapeRatio: Float,
    val colorHue: Float,
    val mutationRate: Float,

    var actionMoveToFood: Float,
    var actionMoveToZoidSO: Float,
    var actionEat: Float,
    var actionReproduce: Float,
    var actionMoveToPosition: Float,

    var limitMoveToFood: Float,
    var limitMoveToZoidSO: Float,
    var limitEat: Float,
    var limitReproduce: Float,
    var limitMoveToPosition: Float
)

class Zoid(
    var genes: Genes
) {
    var age: Float = 2000f
    var positionX: Int = 0
    var positionY: Int = 0

    fun moveTo(targetX: Float, targetY: Float) {
        val speed = 5f
        val dx = targetX - positionX
        val dy = targetY - positionY
        val distance = dist(positionX.toFloat(), positionY.toFloat(), targetX, targetY)

        if (distance < speed) {
            positionX = targetX.toInt()
            positionY = targetY.toInt()
        } else {
            val ratio = speed / distance
            positionX += (dx * ratio).toInt()
            positionY += (dy * ratio).toInt()
        }
    }

    private fun mutateGenes(original: Genes): Genes {
        fun mutate(value: Float, mutationRate: Float): Float {
            return value + Random.nextFloat() * mutationRate * 2 - mutationRate
        }

        return Genes(
            shapeRatio = mutate(original.shapeRatio, original.mutationRate),
            colorHue = mutate(original.colorHue, 10f),
            mutationRate = mutate(original.mutationRate, 0.01f),

            actionMoveToFood = mutate(original.actionMoveToFood, original.mutationRate),
            actionMoveToZoidSO = mutate(original.actionMoveToZoidSO, original.mutationRate),
            actionEat = mutate(original.actionEat, original.mutationRate),
            actionReproduce = mutate(original.actionReproduce, original.mutationRate),
            actionMoveToPosition = mutate(original.actionMoveToPosition, original.mutationRate),

            limitMoveToFood = mutate(original.limitMoveToFood, original.mutationRate),
            limitMoveToZoidSO = mutate(original.limitMoveToZoidSO, original.mutationRate),
            limitEat = mutate(original.limitEat, original.mutationRate),
            limitReproduce = mutate(original.limitReproduce, original.mutationRate),
            limitMoveToPosition = mutate(original.limitMoveToPosition, original.mutationRate)
        )
    }

    fun duplicate(): Zoid {
        val newGenes = mutateGenes(this.genes)
        return Zoid(
            genes = newGenes
        )
    }


    fun eat(foods: MutableList<Food>) {
        val nearbyFood = foods.minByOrNull {
            dist(it.positionX.toFloat(), it.positionY.toFloat(), positionX.toFloat(), positionY.toFloat())
        }
        if (nearbyFood != null) {
            val d = dist(positionX.toFloat(), positionY.toFloat(), nearbyFood.positionX.toFloat(), nearbyFood.positionY.toFloat())
            if (d < genes.limitEat) {
                age += 200f
                foods.remove(nearbyFood)
            }
        }
    }

    fun action(zoids: MutableList<Zoid>, foods: MutableList<Food>) {
        val decision = chooseAction(zoids, foods)

        when {
            decision.startsWith("MOVE_TO") -> {
                val parts = decision.split(" ")
                val x = parts[1].toFloat()
                val y = parts[2].toFloat()
                moveTo(x, y)
            }
            decision == "EAT" -> {
                eat(foods)
            }
            decision.startsWith("DUPLICATE") -> {
                
            }
        }
    }

    fun chooseAction(zoids: List<Zoid>, foods: List<Food>): String {
        val gene = genes
        var bestAction = "IDLE"
        var bestScore = 0f

        // Manger
        val nearestFood = foods.minByOrNull {
            dist(it.positionX.toFloat(), it.positionY.toFloat(), positionX.toFloat(), positionY.toFloat())
        }
        if (nearestFood != null) {
            val distance = dist(nearestFood.positionX.toFloat(), nearestFood.positionY.toFloat(), positionX.toFloat(), positionY.toFloat())
            if (distance < gene.limitEat) {
                val score = gene.actionEat * (1f - distance / gene.limitEat)
                if (score > bestScore) {
                    bestScore = score
                    bestAction = "EAT"
                }
            } else {
                val score = gene.actionMoveToFood * (1f - distance / 500f)
                if (score > bestScore) {
                    bestScore = score
                    bestAction = "MOVE_TO ${nearestFood.positionX} ${nearestFood.positionY}"
                }
            }
        }

        if (age > 1500f && zoids.size < 15) {
            val score = gene.actionReproduce
            if (score > bestScore) {
                bestScore = score
                bestAction = "DUPLICATE"
            }
        }

        // Déplacement aléatoire
        if (bestScore < 0.1f) {
            val targetX = positionX + Random.nextFloat() * 100f - 50f
            val targetY = positionY + Random.nextFloat() * 100f - 50f
            bestAction = "MOVE_TO $targetX $targetY"
        }

        return bestAction
    }

    companion object {
        fun dist(x1: Float, y1: Float, x2: Float, y2: Float): Float {
            return sqrt((x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1))
        }

        fun random(): Zoid {
            val genes = Genes(
                shapeRatio = Random.nextFloat() * 1.5f + 1f,
                colorHue = Random.nextFloat() * 360f,
                mutationRate = Random.nextFloat() * 0.1f,

                actionMoveToFood = Random.nextFloat(),
                actionMoveToZoidSO = Random.nextFloat(),
                actionEat = Random.nextFloat(),
                actionReproduce = Random.nextFloat(),
                actionMoveToPosition = Random.nextFloat(),

                limitMoveToFood = Random.nextFloat() * 500f,
                limitMoveToZoidSO = Random.nextFloat() * 500f,
                limitEat = Random.nextFloat() * 50f + 10f,
                limitReproduce = Random.nextFloat() * 100f + 20f,
                limitMoveToPosition = Random.nextFloat() * 500f
            )

            return Zoid(
                genes = genes
            ).apply {
                positionX = Random.nextInt(0, 800)
                positionY = Random.nextInt(0, 800)
            }
        }
    }
}


