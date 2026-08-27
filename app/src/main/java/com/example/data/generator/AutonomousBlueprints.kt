package com.example.data.generator

import com.example.data.model.TechFramework

data class BlueprintFile(
    val filePath: String,
    val language: String,
    val content: String
)

data class ProjectBlueprint(
    val title: String,
    val description: String,
    val framework: TechFramework,
    val files: List<BlueprintFile>,
    val defaultEnv: Map<String, String>,
    val testScenarios: List<String>
)

object AutonomousBlueprints {

    fun getBlueprintFor(framework: TechFramework, prompt: String): ProjectBlueprint {
        val lower = prompt.lowercase()
        return when {
            lower.contains("e-commerce") || lower.contains("shop") || lower.contains("store") -> eComNextJsBlueprint(prompt)
            lower.contains("agent") || lower.contains("ai") || lower.contains("llm") -> aiAgentStudioBlueprint(prompt)
            lower.contains("fitness") || lower.contains("health") || lower.contains("workout") -> fitnessComposeBlueprint(prompt)
            lower.contains("chat") || lower.contains("collab") || lower.contains("whiteboard") -> realtimeCollabGoBlueprint(prompt)
            lower.contains("finance") || lower.contains("crypto") || lower.contains("bank") -> fintechFastApiBlueprint(prompt)
            else -> when (framework) {
                TechFramework.NEXTJS -> defaultNextJsSaaSBlueprint(prompt)
                TechFramework.KOTLIN_ANDROID -> fitnessComposeBlueprint(prompt)
                TechFramework.FASTAPI_VUE -> fintechFastApiBlueprint(prompt)
                TechFramework.GO_HTMX -> realtimeCollabGoBlueprint(prompt)
                TechFramework.REACT_NATIVE -> expoMobileBlueprint(prompt)
                TechFramework.SPANNERS_REST -> cloudSpannerBlueprint(prompt)
            }
        }
    }

    private fun defaultNextJsSaaSBlueprint(prompt: String): ProjectBlueprint {
        val files = listOf(
            BlueprintFile(
                filePath = "src/app/page.tsx",
                language = "typescript",
                content = """
import React from 'react';
import { MetricsOverview } from '@/components/dashboard/MetricsOverview';
import { ActivityFeed } from '@/components/dashboard/ActivityFeed';
import { QuickActionGrid } from '@/components/dashboard/QuickActionGrid';

export default function DashboardPage() {
  return (
    <main className="min-h-screen bg-slate-950 text-slate-50 p-6 md:p-10 font-sans">
      <header className="flex flex-col md:flex-row md:items-center md:justify-between gap-4 pb-8 border-b border-slate-800">
        <div>
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-emerald-500/10 text-emerald-400 text-xs font-semibold uppercase tracking-wider mb-2 border border-emerald-500/20">
            <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse" />
            Live Cloud Service
          </div>
          <h1 className="text-3xl font-extrabold tracking-tight text-white">Full-Stack SaaS Platform</h1>
          <p className="text-sm text-slate-400 mt-1">Autonomous microservice generated via AutoBuilder AI Studio</p>
        </div>
        <div className="flex items-center gap-3">
          <button className="px-4 py-2 rounded-lg bg-slate-900 hover:bg-slate-800 text-slate-200 border border-slate-700 text-sm font-medium transition-all shadow-sm">
            Export OpenAPI Specs
          </button>
          <button className="px-4 py-2 rounded-lg bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-semibold transition-all shadow-lg shadow-indigo-600/30">
            Create Deployment
          </button>
        </div>
      </header>

      <section className="mt-8">
        <MetricsOverview />
      </section>

      <section className="mt-8 grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-6">
          <QuickActionGrid />
        </div>
        <div>
          <ActivityFeed />
        </div>
      </section>
    </main>
  );
}
""".trimIndent()
            ),
            BlueprintFile(
                filePath = "src/app/api/metrics/route.ts",
                language = "typescript",
                content = """
import { NextResponse } from 'next/server';
import { db } from '@/lib/db';

export async function GET() {
  try {
    const metrics = {
      activeUsers: 14890,
      monthlyRevenue: 84250,
      apiRequestsPerSec: 1420,
      systemHealth: 99.98,
      status: 'HEALTHY',
      timestamp: new Date().toISOString()
    };
    return NextResponse.json({ success: true, data: metrics });
  } catch (error) {
    return NextResponse.json({ success: false, error: 'Database timeout' }, { status: 500 });
  }
}
""".trimIndent()
            ),
            BlueprintFile(
                filePath = "src/components/dashboard/MetricsOverview.tsx",
                language = "typescript",
                content = """
'use client';
import React, { useEffect, useState } from 'react';

export function MetricsOverview() {
  const [stats, setStats] = useState({
    users: '14,890',
    revenue: '$84,250',
    ops: '1,420 req/s',
    uptime: '99.98%'
  });

  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      {[
        { label: 'Active Tenants', val: stats.users, change: '+12.4%', color: 'from-blue-600 to-indigo-600' },
        { label: 'Monthly Recurring', val: stats.revenue, change: '+8.1%', color: 'from-emerald-600 to-teal-600' },
        { label: 'Ingress Throughput', val: stats.ops, change: '+24.5%', color: 'from-amber-600 to-orange-600' },
        { label: 'SLA Reliability', val: stats.uptime, change: 'Optimal', color: 'from-violet-600 to-purple-600' }
      ].map((item, idx) => (
        <div key={idx} className="bg-slate-900/90 border border-slate-800 rounded-2xl p-5 backdrop-blur-md relative overflow-hidden group hover:border-slate-700 transition-all">
          <div className="text-xs uppercase tracking-wider font-medium text-slate-400">{item.label}</div>
          <div className="text-2xl font-bold text-white mt-2">{item.val}</div>
          <div className="mt-3 text-xs text-emerald-400 font-semibold">{item.change} vs last cycle</div>
        </div>
      ))}
    </div>
  );
}
""".trimIndent()
            ),
            BlueprintFile(
                filePath = "prisma/schema.prisma",
                language = "sql",
                content = """
datasource db {
  provider = "postgresql"
  url      = env("DATABASE_URL")
}

generator client {
  provider = "prisma-client-js"
}

model User {
  id        String   @id @default(uuid())
  email     String   @unique
  name      String?
  role      String   @default("USER")
  createdAt DateTime @default(now())
  updatedAt DateTime @updatedAt
  projects  Project[]
}

model Project {
  id          String   @id @default(uuid())
  title       String
  description String?
  userId      String
  user        User     @relation(fields: [userId], references: [id], onDelete: Cascade)
  status      String   @default("ACTIVE")
  createdAt   DateTime @default(now())
}
""".trimIndent()
            ),
            BlueprintFile(
                filePath = "Dockerfile",
                language = "dockerfile",
                content = """
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM node:20-alpine AS runner
WORKDIR /app
ENV NODE_ENV=production
COPY --from=builder /app/public ./public
COPY --from=builder /app/.next/standalone ./
COPY --from=builder /app/.next/static ./.next/static
EXPOSE 3000
CMD ["node", "server.js"]
""".trimIndent()
            )
        )
        return ProjectBlueprint(
            title = "Autonomous Full-Stack SaaS",
            description = prompt.ifBlank { "Modern Next.js 15 enterprise SaaS with Prisma database, metrics dashboard & Docker container" },
            framework = TechFramework.NEXTJS,
            files = files,
            defaultEnv = mapOf("DATABASE_URL" to "postgresql://postgres:secret@db:5432/app", "JWT_SECRET" to "autobuilder-super-secret-key-99"),
            testScenarios = listOf("Metrics API latency < 50ms", "Prisma schema validation", "Docker multi-stage build test")
        )
    }

    private fun aiAgentStudioBlueprint(prompt: String): ProjectBlueprint {
        val files = listOf(
            BlueprintFile(
                filePath = "src/app/agents/workflow/page.tsx",
                language = "typescript",
                content = """
'use client';
import React, { useState } from 'react';

export default function AgentWorkflowCanvas() {
  const [agents, setAgents] = useState([
    { id: '1', name: 'Scraper Agent', model: 'gemini-3.5-flash', status: 'RUNNING', tokens: '14.2k' },
    { id: '2', name: 'Reasoning Synthesizer', model: 'gemini-3.1-pro-preview', status: 'WAITING', tokens: '89.1k' },
    { id: '3', name: 'Deployment Executor', model: 'gemini-3.5-flash', status: 'IDLE', tokens: '4.8k' }
  ]);

  return (
    <div className="min-h-screen bg-[#0a0d14] text-slate-100 p-6">
      <div className="max-w-6xl mx-auto">
        <div className="flex justify-between items-center mb-8">
          <div>
            <h1 className="text-2xl font-bold text-cyan-400">Autonomous LLM Agent Graph</h1>
            <p className="text-xs text-slate-400 mt-1">Multi-agent orchestrator with dynamic context router</p>
          </div>
          <button className="px-4 py-2 rounded-lg bg-cyan-500 hover:bg-cyan-400 text-black font-semibold text-sm shadow-md">
            + Deploy Agent Node
          </button>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {agents.map(a => (
            <div key={a.id} className="bg-slate-900/80 border border-cyan-500/20 rounded-xl p-5 hover:border-cyan-400 transition-all">
              <div className="flex justify-between items-start">
                <span className="text-xs font-mono text-cyan-300">{a.model}</span>
                <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-cyan-950 text-cyan-400 border border-cyan-800">
                  {a.status}
                </span>
              </div>
              <h3 className="text-lg font-bold text-white mt-3">{a.name}</h3>
              <div className="mt-4 pt-4 border-t border-slate-800 text-xs text-slate-400 flex justify-between">
                <span>Tokens Consumed:</span>
                <span className="font-mono text-slate-200">{a.tokens}</span>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
""".trimIndent()
            ),
            BlueprintFile(
                filePath = "src/server/agent_router.py",
                language = "python",
                content = """
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
import asyncio

app = FastAPI(title="Autonomous Agent Router", version="2.0.0")

class PromptRequest(BaseModel):
    task: String
    context: dict = {}
    model_override: str = "gemini-3.5-flash"

@app.post("/api/agents/execute")
async def execute_agent_loop(request: PromptRequest):
    # Route to optimal Gemini model
    execution_plan = [
        {"step": 1, "agent": "Discovery", "status": "COMPLETED"},
        {"step": 2, "agent": "CodeSynthesizer", "status": "ACTIVE"},
        {"step": 3, "agent": "Verification", "status": "QUEUED"}
    ]
    return {
        "success": True,
        "plan": execution_plan,
        "status": "PROCESSING"
    }
""".trimIndent()
            ),
            BlueprintFile(
                filePath = "docker-compose.yml",
                language = "yaml",
                content = """
version: '3.8'
services:
  frontend:
    build: .
    ports:
      - "3000:3000"
    environment:
      - API_URL=http://backend:8000
  backend:
    build: ./src/server
    ports:
      - "8000:8000"
    environment:
      - GEMINI_API_KEY=${"$"}{GEMINI_API_KEY}
""".trimIndent()
            )
        )
        return ProjectBlueprint(
            title = "Autonomous AI Agent Orchestrator",
            description = prompt.ifBlank { "Multi-agent autonomous system with real-time model routing, workflow graph & FastAPI engine" },
            framework = TechFramework.FASTAPI_VUE,
            files = files,
            defaultEnv = mapOf("GEMINI_API_KEY" to "server-key-injected", "REDIS_HOST" to "redis:6379"),
            testScenarios = listOf("Agent graph pipeline resolution", "FastAPI endpoint latency", "Docker Compose inter-service link")
        )
    }

    private fun eComNextJsBlueprint(prompt: String): ProjectBlueprint {
        val files = listOf(
            BlueprintFile(
                filePath = "src/app/store/page.tsx",
                language = "typescript",
                content = """
'use client';
import React, { useState } from 'react';

export default function StoreCatalog() {
  const [cart, setCart] = useState<number[]>([]);
  const items = [
    { id: 1, title: 'Autonomous Neural Dev Server', price: 499, tag: 'Hardware' },
    { id: 2, title: 'Cloud Spanner Ultra Cluster', price: 1290, tag: 'Infrastructure' },
    { id: 3, title: 'Cursor Agent Enterprise License', price: 199, tag: 'Developer Tools' }
  ];

  return (
    <div className="min-h-screen bg-slate-950 text-white p-8">
      <div className="flex justify-between items-center mb-8 border-b border-slate-800 pb-4">
        <h1 className="text-2xl font-bold text-emerald-400">E-Commerce Marketplace</h1>
        <div className="px-4 py-2 rounded-lg bg-slate-900 border border-slate-800 text-sm font-semibold">
          Cart Items: <span className="text-emerald-400">{cart.length}</span>
        </div>
      </div>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        {items.map(item => (
          <div key={item.id} className="bg-slate-900 border border-slate-800 rounded-xl p-6 hover:border-emerald-500/50 transition-all">
            <span className="text-xs uppercase text-slate-400 font-mono">{item.tag}</span>
            <h3 className="text-lg font-bold mt-2">{item.title}</h3>
            <div className="text-2xl font-extrabold text-emerald-400 mt-4">${'$'}{item.price}</div>
            <button 
              onClick={() => setCart([...cart, item.id])}
              className="mt-6 w-full py-2.5 rounded-lg bg-emerald-600 hover:bg-emerald-500 text-white font-semibold text-sm shadow-md transition-all">
              Add to Basket
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}
""".trimIndent()
            ),
            BlueprintFile(
                filePath = "src/app/api/checkout/route.ts",
                language = "typescript",
                content = """
import { NextResponse } from 'next/server';

export async function POST(req: Request) {
  const body = await req.json();
  // Simulate Stripe Checkout session creation
  const sessionUrl = `https://checkout.stripe.com/pay/cs_test_${'$'}{Date.now()}`;
  return NextResponse.json({ success: true, checkoutUrl: sessionUrl, orderId: "ord_" + Math.random().toString(36).substring(7) });
}
""".trimIndent()
            )
        )
        return ProjectBlueprint(
            title = "Autonomous E-Commerce Store",
            description = prompt.ifBlank { "Modern storefront with Stripe payment integration, cart state, and real-time inventory" },
            framework = TechFramework.NEXTJS,
            files = files,
            defaultEnv = mapOf("STRIPE_SECRET_KEY" to "sk_test_51..."),
            testScenarios = listOf("Stripe session creation", "Cart state persistence")
        )
    }

    private fun fitnessComposeBlueprint(prompt: String): ProjectBlueprint {
        val files = listOf(
            BlueprintFile(
                filePath = "app/src/main/java/com/fitness/ui/DashboardScreen.kt",
                language = "kotlin",
                content = """
package com.fitness.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FitnessDashboard(modifier: Modifier = Modifier) {
    var stepCount by remember { mutableStateOf(8420) }
    var caloriesBurned by remember { mutableStateOf(530) }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text("Daily Activity Tracker", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Steps Today: ${'$'}stepCount / 10,000")
                LinearProgressIndicator(
                    progress = { stepCount / 10000f },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
            }
        }
    }
}
""".trimIndent()
            )
        )
        return ProjectBlueprint(
            title = "Fitness & Health Android App",
            description = prompt.ifBlank { "Jetpack Compose mobile fitness tracker with Room database and real-time health metrics" },
            framework = TechFramework.KOTLIN_ANDROID,
            files = files,
            defaultEnv = mapOf("APP_ENV" to "production"),
            testScenarios = listOf("Compose step progress calculation", "Room DB insert test")
        )
    }

    private fun realtimeCollabGoBlueprint(prompt: String): ProjectBlueprint {
        val files = listOf(
            BlueprintFile(
                filePath = "main.go",
                language = "go",
                content = """
package main

import (
    "log"
    "github.com/gofiber/fiber/v2"
)

func main() {
    app := fiber.New()

    app.Get("/health", func(c *fiber.Ctx) error {
        return c.JSON(fiber.Map{"status": "UP", "uptime": "99.99%"})
    })

    log.Fatal(app.Listen(":8080"))
}
""".trimIndent()
            )
        )
        return ProjectBlueprint(
            title = "Real-Time Collaboration Hub",
            description = prompt.ifBlank { "High-throughput Go Fiber backend with WebSockets and HTMX frontend" },
            framework = TechFramework.GO_HTMX,
            files = files,
            defaultEnv = mapOf("PORT" to "8080"),
            testScenarios = listOf("Go Fiber healthcheck ping", "WebSocket handshake")
        )
    }

    private fun fintechFastApiBlueprint(prompt: String): ProjectBlueprint {
        val files = listOf(
            BlueprintFile(
                filePath = "src/main.py",
                language = "python",
                content = """
from fastapi import FastAPI

app = FastAPI(title="Fintech Asset API")

@app.get("/api/portfolio")
def get_portfolio():
    return {
        "net_worth": 128450.00,
        "assets": [
            {"symbol": "BTC", "allocation": 0.45},
            {"symbol": "ETH", "allocation": 0.35},
            {"symbol": "USDC", "allocation": 0.20}
        ]
    }
""".trimIndent()
            )
        )
        return ProjectBlueprint(
            title = "Fintech & Crypto Portfolio",
            description = prompt.ifBlank { "FastAPI microservice with real-time price feeds and analytics" },
            framework = TechFramework.FASTAPI_VUE,
            files = files,
            defaultEnv = mapOf("CRYPTO_API_KEY" to "demo_key"),
            testScenarios = listOf("Portfolio balance precision", "FastAPI JSON schema test")
        )
    }

    private fun expoMobileBlueprint(prompt: String): ProjectBlueprint {
        val files = listOf(
            BlueprintFile(
                filePath = "app/index.tsx",
                language = "typescript",
                content = """
import { View, Text, StyleSheet } from 'react-native';

export default function HomeScreen() {
  return (
    <View style={styles.container}>
      <Text style={styles.title}>Autonomous Mobile App</Text>
      <Text style={styles.subtitle}>Generated via AutoBuilder Expo Engine</Text>
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#090d16', alignItems: 'center', justifyContent: 'center' },
  title: { fontSize: 24, fontWeight: 'bold', color: '#38bdf8' },
  subtitle: { fontSize: 14, color: '#94a3b8', marginTop: 8 }
});
""".trimIndent()
            )
        )
        return ProjectBlueprint(
            title = "Cross-Platform Mobile App",
            description = prompt.ifBlank { "Expo React Native app with NativeWind styling and file-based routing" },
            framework = TechFramework.REACT_NATIVE,
            files = files,
            defaultEnv = mapOf("EXPO_PUBLIC_API_URL" to "https://api.build.run"),
            testScenarios = listOf("Expo router path resolution", "React Native View hierarchy")
        )
    }

    private fun cloudSpannerBlueprint(prompt: String): ProjectBlueprint {
        val files = listOf(
            BlueprintFile(
                filePath = "src/index.js",
                language = "javascript",
                content = """
const express = require('express');
const app = express();
app.use(express.json());

app.get('/api/spanner/query', async (req, res) => {
  res.json({
    database: "projects/cloud-spanner/instances/primary/databases/app-db",
    status: "CONNECTED",
    recordsCount: 45000
  });
});

app.listen(5000, () => console.log('Spanner REST API running on port 5000'));
""".trimIndent()
            )
        )
        return ProjectBlueprint(
            title = "Cloud Spanner High-Scale Microservice",
            description = prompt.ifBlank { "Globally distributed Google Cloud Spanner microservice with Node.js" },
            framework = TechFramework.SPANNERS_REST,
            files = files,
            defaultEnv = mapOf("GOOGLE_CLOUD_PROJECT" to "cloud-spanner-prod"),
            testScenarios = listOf("Spanner connection pool test", "SQL latency benchmark")
        )
    }
}
