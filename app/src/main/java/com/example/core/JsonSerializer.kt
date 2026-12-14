package com.example.core

import org.json.JSONArray
import org.json.JSONObject

object JsonSerializer {

    fun profileToJson(profile: PlayerProfile, pretty: Boolean = true): String {
        val root = JSONObject().apply {
            put("schemaVersion", profile.schemaVersion)
            put("playerNick", profile.playerNick)
            put("peripheral", profile.peripheral.label)
            put("sensitivityNotes", profile.sensitivityNotes)
            put("experienceTier", profile.experienceTier.label)
            put("isFirstOfficialTournament", profile.isFirstOfficialTournament)
            put("selectedRank", profile.selectedRank.label)
            put("activeTournamentId", profile.activeTournamentId)
            put("feedUrl", profile.feedUrl)
            put("lastProfileUpdateMillis", profile.lastProfileUpdateMillis)
            put("favoriteTournamentIds", JSONArray().apply {
                profile.favoriteTournamentIds.forEach { put(it) }
            })
            put("readUpdateIds", JSONArray().apply {
                profile.readUpdateIds.forEach { put(it) }
            })
            put("tournamentOverrides", JSONObject().apply {
                profile.tournamentOverrides.forEach { (id, ov) ->
                    put(id, JSONObject().apply {
                        put("customMapImageUrl", ov.customMapImageUrl)
                        put("poiDropZone", ov.poiDropZone)
                        put("planBPoiDropZone", ov.planBPoiDropZone)
                        put("rotationNote", ov.rotationNote)
                        put("hudMatchesPlayed", ov.hudMatchesPlayed)
                        put("hudManualPointsOffset", ov.hudManualPointsOffset)
                        put("hudTargetPoints", ov.hudTargetPoints)
                    })
                }
            })
            put("customWeaponsByTournament", JSONObject().apply {
                profile.customWeaponsByTournament.forEach { (tId, weapons) ->
                    put(tId, JSONArray().apply {
                        weapons.forEach { w ->
                            put(JSONObject().apply {
                                put("id", w.id)
                                put("name", w.name)
                                put("rarity", w.rarity.label)
                                put("imageUrl", w.imageUrl)
                                put("tacticalNote", w.tacticalNote)
                            })
                        }
                    })
                }
            })
            put("customLootByTournament", JSONObject().apply {
                profile.customLootByTournament.forEach { (tId, loots) ->
                    put(tId, JSONArray().apply {
                        loots.forEach { l ->
                            put(JSONObject().apply {
                                put("id", l.id)
                                put("zoneName", l.zoneName)
                                put("normalChests", l.normalChests)
                                put("rareChests", l.rareChests)
                                put("ammoBoxes", l.ammoBoxes)
                                put("ammo", JSONObject().apply {
                                    put("light", l.ammo.light)
                                    put("medium", l.ammo.medium)
                                    put("heavy", l.ammo.heavy)
                                    put("shells", l.ammo.shells)
                                    put("rockets", l.ammo.rockets)
                                })
                                put("notes", l.notes)
                            })
                        }
                    })
                }
            })
            put("trainingAgenda", JSONArray().apply {
                profile.trainingAgenda.forEach { tr ->
                    put(JSONObject().apply {
                        put("id", tr.id)
                        put("dayLabel", tr.dayLabel)
                        put("timeLabel", tr.timeLabel)
                        put("focus", tr.focus.label)
                        put("notes", tr.notes)
                        put("completed", tr.completed)
                    })
                }
            })
            put("sessionRecords", JSONArray().apply {
                profile.sessionRecords.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("tournamentId", s.tournamentId)
                        put("tournamentName", s.tournamentName)
                        put("mode", s.mode.label)
                        put("teammateOrTeam", s.teammateOrTeam)
                        put("placement", s.placement)
                        put("eliminations", s.eliminations)
                        put("placementPoints", s.placementPoints)
                        put("eliminationPoints", s.eliminationPoints)
                        put("totalPoints", s.totalPoints)
                        put("mapName", s.mapName)
                        put("notes", s.notes)
                        put("timestampMillis", s.timestampMillis)
                        put("playerRankAtMatch", s.playerRankAtMatch.label)
                        put("peripheralAtMatch", s.peripheralAtMatch.label)
                        put("isDebutMatch", s.isDebutMatch)
                        put("critiqueTags", JSONArray().apply {
                            s.critiqueTags.forEach { put(it.label) }
                        })
                        if (s.debutScore10 != null) put("debutScore10", s.debutScore10)
                        if (s.debutGrade != null) put("debutGrade", s.debutGrade)
                    })
                }
            })
        }
        return if (pretty) root.toString(2) else root.toString()
    }

    fun competitiveDataToJson(data: CompetitiveData, pretty: Boolean = false): String {
        val root = JSONObject().apply {
            put("isMockData", data.isMockData)
            put("dataVersion", data.dataVersion)
            put("lastUpdatedIso", data.lastUpdatedIso)
            put("activeSeason", JSONObject().apply {
                put("id", data.activeSeason.id)
                put("name", data.activeSeason.name)
                put("subtitle", data.activeSeason.subtitle)
                put("endTimeMillis", data.activeSeason.endTimeMillis)
                put("rankedSummary", data.activeSeason.rankedSummary)
                put("activeMapPool", data.activeSeason.activeMapPool)
            })
            put("seasonHistory", JSONArray().apply {
                data.seasonHistory.forEach { h ->
                    put(JSONObject().apply {
                        put("id", h.id)
                        put("seasonName", h.seasonName)
                        put("periodLabel", h.periodLabel)
                        put("rankedChanges", h.rankedChanges)
                        put("mapRotationSummary", h.mapRotationSummary)
                    })
                }
            })
            put("updatesBoard", JSONArray().apply {
                data.updatesBoard.forEach { u ->
                    put(JSONObject().apply {
                        put("id", u.id)
                        put("category", u.category.label)
                        put("title", u.title)
                        put("summary", u.summary)
                        put("publishedAtMillis", u.publishedAtMillis)
                    })
                }
            })
            put("tournaments", JSONArray().apply {
                data.tournaments.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("name", t.name)
                        put("region", t.region.code)
                        put("mode", t.mode.label)
                        put("teamSizeLabel", t.teamSizeLabel)
                        put("status", t.status.label)
                        put("minRank", t.minRank.label)
                        put("startTimeMillis", t.startTimeMillis)
                        put("endTimeMillis", t.endTimeMillis)
                        put("sessionDurationMinutes", t.sessionDurationMinutes)
                        put("maxMatchesPerSession", t.maxMatchesPerSession)
                        put("targetPointsDefault", t.targetPointsDefault)
                        put("mapName", t.mapName)
                        put("mapImageUrl", t.mapImageUrl)
                        put("defaultPoi", t.defaultPoi)
                        put("defaultPlanBPoi", t.defaultPlanBPoi)
                        put("defaultRotationNote", t.defaultRotationNote)
                        put("roundsSummary", t.roundsSummary)
                        put("scoringRule", JSONObject().apply {
                            put("pointsPerElimination", t.scoringRule.pointsPerElimination)
                            put("description", t.scoringRule.description)
                            put("placementPointsTop1To10", JSONObject().apply {
                                t.scoringRule.placementPointsTop1To10.forEach { (k, v) ->
                                    put(k.toString(), v)
                                }
                            })
                            put("extraTiers", JSONArray().apply {
                                t.scoringRule.extraTiers.forEach { tier ->
                                    put(JSONObject().apply {
                                        put("maxRank", tier.maxRank)
                                        put("label", tier.label)
                                        put("totalPointsAtRank", tier.totalPointsAtRank)
                                    })
                                }
                            })
                        })
                        put("rewards", JSONArray().apply {
                            t.rewards.forEach { r ->
                                put(JSONObject().apply {
                                    put("id", r.id)
                                    put("title", r.title)
                                    put("criteriaType", r.criteriaType.label)
                                    put("requirementText", r.requirementText)
                                    put("imageUrl", r.imageUrl)
                                })
                            }
                        })
                        put("defaultWeapons", JSONArray().apply {
                            t.defaultWeapons.forEach { w ->
                                put(JSONObject().apply {
                                    put("id", w.id)
                                    put("name", w.name)
                                    put("rarity", w.rarity.label)
                                    put("imageUrl", w.imageUrl)
                                    put("tacticalNote", w.tacticalNote)
                                })
                            }
                        })
                        put("defaultLoot", JSONArray().apply {
                            t.defaultLoot.forEach { l ->
                                put(JSONObject().apply {
                                    put("id", l.id)
                                    put("zoneName", l.zoneName)
                                    put("normalChests", l.normalChests)
                                    put("rareChests", l.rareChests)
                                    put("ammoBoxes", l.ammoBoxes)
                                    put("ammo", JSONObject().apply {
                                        put("light", l.ammo.light)
                                        put("medium", l.ammo.medium)
                                        put("heavy", l.ammo.heavy)
                                        put("shells", l.ammo.shells)
                                        put("rockets", l.ammo.rockets)
                                    })
                                    put("notes", l.notes)
                                })
                            }
                        })
                    })
                }
            })
        }
        return if (pretty) root.toString(2) else root.toString()
    }
}
