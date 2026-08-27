package com.example.data.generator

import com.example.data.model.DiffLine
import com.example.data.model.DiffLineType

object DiffEngine {
    fun computeDiff(originalText: String, newText: String): List<DiffLine> {
        val originalLines = if (originalText.isEmpty()) emptyList() else originalText.lines()
        val newLines = if (newText.isEmpty()) emptyList() else newText.lines()

        val diffs = mutableListOf<DiffLine>()

        // Simple Myers/LCS diff algorithm for clean line-by-line comparison
        val lcsMatrix = Array(originalLines.size + 1) { IntArray(newLines.size + 1) }

        for (i in 0 until originalLines.size) {
            for (j in 0 until newLines.size) {
                if (originalLines[i] == newLines[j]) {
                    lcsMatrix[i + 1][j + 1] = lcsMatrix[i][j] + 1
                } else {
                    lcsMatrix[i + 1][j + 1] = maxOf(lcsMatrix[i + 1][j], lcsMatrix[i][j + 1])
                }
            }
        }

        var i = originalLines.size
        var j = newLines.size
        val reversedDiff = mutableListOf<DiffLine>()

        while (i > 0 || j > 0) {
            if (i > 0 && j > 0 && originalLines[i - 1] == newLines[j - 1]) {
                reversedDiff.add(
                    DiffLine(
                        type = DiffLineType.SAME,
                        oldLineNumber = i,
                        newLineNumber = j,
                        text = originalLines[i - 1]
                    )
                )
                i--
                j--
            } else if (j > 0 && (i == 0 || lcsMatrix[i][j - 1] >= lcsMatrix[i - 1][j])) {
                reversedDiff.add(
                    DiffLine(
                        type = DiffLineType.ADDED,
                        oldLineNumber = null,
                        newLineNumber = j,
                        text = newLines[j - 1]
                    )
                )
                j--
            } else if (i > 0 && (j == 0 || lcsMatrix[i][j - 1] < lcsMatrix[i - 1][j])) {
                reversedDiff.add(
                    DiffLine(
                        type = DiffLineType.REMOVED,
                        oldLineNumber = i,
                        newLineNumber = null,
                        text = originalLines[i - 1]
                    )
                )
                i--
            }
        }

        return reversedDiff.reversed()
    }

    data class DiffStats(val additions: Int, val deletions: Int)

    fun getStats(diffLines: List<DiffLine>): DiffStats {
        var add = 0
        var del = 0
        diffLines.forEach {
            if (it.type == DiffLineType.ADDED) add++
            if (it.type == DiffLineType.REMOVED) del++
        }
        return DiffStats(add, del)
    }
}
