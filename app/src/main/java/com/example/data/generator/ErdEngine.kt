package com.example.data.generator

import com.example.data.model.ColumnType
import com.example.data.model.ErdColumn
import com.example.data.model.ErdEntity
import com.example.data.model.ErdRelation
import com.example.data.model.TechFramework

object ErdEngine {

    fun getDefaultSchemaFor(framework: TechFramework): List<ErdEntity> {
        return when (framework) {
            TechFramework.NEXTJS, TechFramework.SPANNERS_REST -> listOf(
                ErdEntity(
                    id = "ent_user",
                    name = "User",
                    tableName = "users",
                    description = "Core user identity, OAuth credentials, and role permissions",
                    columns = listOf(
                        ErdColumn("id", ColumnType.UUID, isPrimaryKey = true),
                        ErdColumn("email", ColumnType.STRING, isUnique = true),
                        ErdColumn("name", ColumnType.STRING, isNullable = true),
                        ErdColumn("role", ColumnType.ENUM, defaultValue = "'DEVELOPER'"),
                        ErdColumn("createdAt", ColumnType.TIMESTAMP, defaultValue = "NOW()"),
                        ErdColumn("updatedAt", ColumnType.TIMESTAMP, defaultValue = "NOW()")
                    ),
                    positionX = 0f,
                    positionY = 0f
                ),
                ErdEntity(
                    id = "ent_project",
                    name = "Project",
                    tableName = "projects",
                    description = "Autonomous workspace repositories and build configurations",
                    columns = listOf(
                        ErdColumn("id", ColumnType.UUID, isPrimaryKey = true),
                        ErdColumn("userId", ColumnType.UUID, foreignKeyRef = "User.id"),
                        ErdColumn("title", ColumnType.STRING),
                        ErdColumn("slug", ColumnType.STRING, isUnique = true),
                        ErdColumn("framework", ColumnType.ENUM),
                        ErdColumn("status", ColumnType.ENUM, defaultValue = "'PLANNING'"),
                        ErdColumn("deployedUrl", ColumnType.STRING, isNullable = true),
                        ErdColumn("createdAt", ColumnType.TIMESTAMP, defaultValue = "NOW()")
                    ),
                    positionX = 260f,
                    positionY = 0f
                ),
                ErdEntity(
                    id = "ent_deployment",
                    name = "Deployment",
                    tableName = "deployments",
                    description = "Cloud Run and Edge deployment logs and SSL records",
                    columns = listOf(
                        ErdColumn("id", ColumnType.UUID, isPrimaryKey = true),
                        ErdColumn("projectId", ColumnType.UUID, foreignKeyRef = "Project.id"),
                        ErdColumn("target", ColumnType.STRING),
                        ErdColumn("status", ColumnType.ENUM, defaultValue = "'LIVE'"),
                        ErdColumn("liveUrl", ColumnType.STRING),
                        ErdColumn("latencyMs", ColumnType.INT, defaultValue = "24"),
                        ErdColumn("sslActive", ColumnType.BOOLEAN, defaultValue = "true"),
                        ErdColumn("deployedAt", ColumnType.TIMESTAMP, defaultValue = "NOW()")
                    ),
                    positionX = 260f,
                    positionY = 320f
                ),
                ErdEntity(
                    id = "ent_api_route",
                    name = "ApiRoute",
                    tableName = "api_routes",
                    description = "Synthesized REST and GraphQL endpoint configurations",
                    columns = listOf(
                        ErdColumn("id", ColumnType.UUID, isPrimaryKey = true),
                        ErdColumn("projectId", ColumnType.UUID, foreignKeyRef = "Project.id"),
                        ErdColumn("path", ColumnType.STRING),
                        ErdColumn("method", ColumnType.STRING),
                        ErdColumn("rateLimit", ColumnType.INT, defaultValue = "1000"),
                        ErdColumn("requiresAuth", ColumnType.BOOLEAN, defaultValue = "true")
                    ),
                    positionX = 0f,
                    positionY = 320f
                )
            )
            TechFramework.KOTLIN_ANDROID -> listOf(
                ErdEntity(
                    id = "ent_project_room",
                    name = "ProjectEntity",
                    tableName = "projects",
                    description = "Local Room table for offline project persistence",
                    columns = listOf(
                        ErdColumn("id", ColumnType.BIGINT, isPrimaryKey = true),
                        ErdColumn("title", ColumnType.STRING),
                        ErdColumn("prompt", ColumnType.TEXT),
                        ErdColumn("framework", ColumnType.STRING),
                        ErdColumn("status", ColumnType.STRING),
                        ErdColumn("createdAt", ColumnType.BIGINT)
                    )
                ),
                ErdEntity(
                    id = "ent_file_room",
                    name = "ProjectFileEntity",
                    tableName = "project_files",
                    description = "Codebase files with diff state",
                    columns = listOf(
                        ErdColumn("id", ColumnType.BIGINT, isPrimaryKey = true),
                        ErdColumn("projectId", ColumnType.BIGINT, foreignKeyRef = "ProjectEntity.id"),
                        ErdColumn("filePath", ColumnType.STRING),
                        ErdColumn("content", ColumnType.TEXT),
                        ErdColumn("language", ColumnType.STRING),
                        ErdColumn("diffStatus", ColumnType.STRING)
                    )
                )
            )
            else -> listOf(
                ErdEntity(
                    id = "ent_item",
                    name = "Item",
                    tableName = "items",
                    description = "Generic application data record",
                    columns = listOf(
                        ErdColumn("id", ColumnType.UUID, isPrimaryKey = true),
                        ErdColumn("name", ColumnType.STRING),
                        ErdColumn("metadata", ColumnType.JSONB, isNullable = true),
                        ErdColumn("createdAt", ColumnType.TIMESTAMP)
                    )
                )
            )
        }
    }

    fun getRelationsFor(entities: List<ErdEntity>): List<ErdRelation> {
        val relations = mutableListOf<ErdRelation>()
        entities.forEach { entity ->
            entity.columns.forEach { col ->
                if (!col.foreignKeyRef.isNullOrBlank()) {
                    val parts = col.foreignKeyRef.split(".")
                    if (parts.size == 2) {
                        relations.add(
                            ErdRelation(
                                sourceEntity = entity.name,
                                sourceColumn = col.name,
                                targetEntity = parts[0],
                                targetColumn = parts[1],
                                relationType = "1:N"
                            )
                        )
                    }
                }
            }
        }
        return relations
    }

    fun exportToPrisma(entities: List<ErdEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("// Generated by AutoBuilder ERD Engine")
        sb.appendLine("datasource db {")
        sb.appendLine("  provider = \"postgresql\"")
        sb.appendLine("  url      = env(\"DATABASE_URL\")")
        sb.appendLine("}")
        sb.appendLine()
        sb.appendLine("generator client {")
        sb.appendLine("  provider = \"prisma-client-js\"")
        sb.appendLine("}")
        sb.appendLine()

        entities.forEach { entity ->
            sb.appendLine("model ${entity.name} {")
            entity.columns.forEach { col ->
                val prismaType = when (col.type) {
                    ColumnType.UUID -> "String   @id @default(uuid())"
                    ColumnType.STRING -> if (col.isPrimaryKey) "String   @id @default(cuid())" else "String" + if (col.isNullable) "?" else ""
                    ColumnType.TEXT -> "String" + if (col.isNullable) "?" else ""
                    ColumnType.INT -> "Int" + if (col.isNullable) "?" else ""
                    ColumnType.BIGINT -> "BigInt" + if (col.isNullable) "?" else ""
                    ColumnType.BOOLEAN -> "Boolean" + (if (col.defaultValue != null) "  @default(${col.defaultValue})" else "")
                    ColumnType.TIMESTAMP -> "DateTime" + (if (col.defaultValue != null) " @default(now())" else "")
                    ColumnType.JSONB -> "Json" + if (col.isNullable) "?" else ""
                    ColumnType.ENUM -> "String" + (if (col.defaultValue != null) "  @default(${col.defaultValue})" else "")
                }
                val uniqueAttr = if (col.isUnique) " @unique" else ""
                sb.appendLine("  ${col.name.padEnd(14)} $prismaType$uniqueAttr")
            }
            sb.appendLine("  @@map(\"${entity.tableName}\")")
            sb.appendLine("}")
            sb.appendLine()
        }
        return sb.toString()
    }

    fun exportToSql(entities: List<ErdEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("-- AutoBuilder Autonomous SQL Migration DDL")
        sb.appendLine("-- Compatible with PostgreSQL, Cloud Spanner & Supabase")
        sb.appendLine()

        entities.forEach { entity ->
            sb.appendLine("CREATE TABLE IF NOT EXISTS ${entity.tableName} (")
            val colDefs = entity.columns.map { col ->
                val typeStr = when (col.type) {
                    ColumnType.UUID -> "UUID"
                    ColumnType.STRING -> "VARCHAR(255)"
                    ColumnType.TEXT -> "TEXT"
                    ColumnType.INT -> "INTEGER"
                    ColumnType.BIGINT -> "BIGINT"
                    ColumnType.BOOLEAN -> "BOOLEAN"
                    ColumnType.TIMESTAMP -> "TIMESTAMP WITH TIME ZONE"
                    ColumnType.JSONB -> "JSONB"
                    ColumnType.ENUM -> "VARCHAR(50)"
                }
                val pkStr = if (col.isPrimaryKey) " PRIMARY KEY" else ""
                val notNullStr = if (!col.isNullable && !col.isPrimaryKey) " NOT NULL" else ""
                val defaultStr = if (col.defaultValue != null) " DEFAULT ${col.defaultValue}" else ""
                val uniqueStr = if (col.isUnique) " UNIQUE" else ""
                "    ${col.name.padEnd(16)} $typeStr$pkStr$notNullStr$defaultStr$uniqueStr"
            }
            sb.appendLine(colDefs.joinToString(",\n"))
            sb.appendLine(");")
            sb.appendLine()
        }
        return sb.toString()
    }
}
