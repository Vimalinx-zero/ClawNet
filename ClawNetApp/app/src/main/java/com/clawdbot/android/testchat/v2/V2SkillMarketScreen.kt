package com.clawdbot.android.testchat.v2

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.clawdbot.android.R
import com.clawdbot.android.ui.manusIsDarkMode

private enum class MarketPane { Catalog, Advisor }

private const val MARKET_TRIAL_TOKEN_LIMIT = 3000

internal data class MarketSuiteSelection(
  val bundleId: String,
  val title: String,
  val modelTierId: String,
  val identityId: String,
)

internal val DEFAULT_MARKET_SUITE =
  MarketSuiteSelection(
    bundleId = "growth-conversion",
    title = "转化加速套件",
    modelTierId = "m2.5",
    identityId = "ecom",
  )

private data class SkillCategory(
  val id: String,
  val title: String,
)

private data class SkillPackage(
  val id: String,
  val categoryId: String,
  val badge: String,
  val title: String,
  val subtitle: String,
  val meta: String,
  val modelTierId: String,
  val identityId: String,
  val skills: List<String>,
)

private data class SkillOption(
  val id: String,
  val categoryId: String,
  val label: String,
)

private data class SkillMarketMessage(
  val fromUser: Boolean,
  val text: String,
)

private data class SkillRecommendation(
  val assistantName: String,
  val modelTierId: String,
  val identityId: String,
  val skills: List<String>,
)

private val MARKET_CATEGORIES =
  listOf(
    SkillCategory(id = "all", title = "全部"),
    SkillCategory(id = "growth", title = "增长"),
    SkillCategory(id = "content", title = "内容"),
    SkillCategory(id = "writing", title = "文书"),
    SkillCategory(id = "ops", title = "运营"),
  )

private val MARKET_PACKAGES =
  listOf(
    SkillPackage(
      id = "growth-conversion",
      categoryId = "growth",
      badge = "招牌",
      title = "转化加速套件",
      subtitle = "投放文案 + 落地页 + 私域链路一体化",
      meta = "适配高频活动和大促场景",
      modelTierId = "m2.5",
      identityId = "ecom",
      skills = listOf("growth-strategy", "ad-copy", "funnel-analysis", "crm-playbook"),
    ),
    SkillPackage(
      id = "growth-retention",
      categoryId = "growth",
      badge = "精选",
      title = "复购运营套件",
      subtitle = "用户分层 + 复购节奏 + 唤回脚本",
      meta = "适配存量用户运营",
      modelTierId = "m2.1",
      identityId = "ecom",
      skills = listOf("crm-playbook", "funnel-analysis", "growth-strategy"),
    ),
    SkillPackage(
      id = "content-video",
      categoryId = "content",
      badge = "热销",
      title = "短视频爆款套件",
      subtitle = "选题库 + 钩子句 + 脚本节奏",
      meta = "适配日更内容团队",
      modelTierId = "m2.5",
      identityId = "media",
      skills = listOf("topic-mining", "hook-writing", "script-outline", "content-review"),
    ),
    SkillPackage(
      id = "content-live",
      categoryId = "content",
      badge = "新推",
      title = "直播话术套件",
      subtitle = "开场话术 + 节奏控场 + 成交收口",
      meta = "适配直播口播与导购",
      modelTierId = "m2.1",
      identityId = "media",
      skills = listOf("hook-writing", "script-outline", "content-review"),
    ),
    SkillPackage(
      id = "writing-docs",
      categoryId = "writing",
      badge = "经典",
      title = "文书提效套件",
      subtitle = "资料整理 + 结构润色 + 正式输出",
      meta = "适配汇报、方案与长文档",
      modelTierId = "m2.1",
      identityId = "docs",
      skills = listOf("briefing", "structure-polish", "summarize", "tone-control"),
    ),
    SkillPackage(
      id = "ops-analysis",
      categoryId = "ops",
      badge = "推荐",
      title = "运营分析套件",
      subtitle = "数据拆解 + 问题定位 + 改进建议",
      meta = "适配周报/月报复盘",
      modelTierId = "m2.5",
      identityId = "docs",
      skills = listOf("funnel-analysis", "summarize", "growth-strategy"),
    ),
  )

private val MARKET_SKILLS =
  listOf(
    SkillOption(id = "growth-strategy", categoryId = "growth", label = "增长策略"),
    SkillOption(id = "ad-copy", categoryId = "growth", label = "广告文案"),
    SkillOption(id = "crm-playbook", categoryId = "ops", label = "私域运营"),
    SkillOption(id = "funnel-analysis", categoryId = "ops", label = "漏斗分析"),
    SkillOption(id = "topic-mining", categoryId = "content", label = "选题挖掘"),
    SkillOption(id = "hook-writing", categoryId = "content", label = "开头钩子"),
    SkillOption(id = "script-outline", categoryId = "content", label = "脚本提纲"),
    SkillOption(id = "content-review", categoryId = "content", label = "内容复盘"),
    SkillOption(id = "briefing", categoryId = "writing", label = "资料简报"),
    SkillOption(id = "structure-polish", categoryId = "writing", label = "结构润色"),
    SkillOption(id = "summarize", categoryId = "writing", label = "快速总结"),
    SkillOption(id = "tone-control", categoryId = "writing", label = "语气改写"),
  )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SkillMarketScreen(
  isAuthenticated: Boolean,
  initialSelectedBundleId: String?,
  onRequireLogin: () -> Unit,
  onSelectBundle: (MarketSuiteSelection) -> Unit,
  onStartTrial: (MarketSuiteSelection) -> Unit,
) {
  val isDark = manusIsDarkMode()
  var activePane by rememberSaveable { mutableStateOf(MarketPane.Catalog) }
  var selectedCategoryId by rememberSaveable { mutableStateOf("all") }
  var selectedPackageId by rememberSaveable(initialSelectedBundleId) { mutableStateOf(initialSelectedBundleId) }
  var selectedSkillIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
  var detailTarget by remember { mutableStateOf<SkillPackage?>(null) }
  var chatInput by rememberSaveable { mutableStateOf("") }
  var latestRecommendation by remember { mutableStateOf<SkillRecommendation?>(null) }
  val messages = remember { mutableStateListOf<SkillMarketMessage>() }

  val selectedPackage = MARKET_PACKAGES.firstOrNull { it.id == selectedPackageId }

  val filteredPackages =
    if (selectedCategoryId == "all") MARKET_PACKAGES
    else MARKET_PACKAGES.filter { it.categoryId == selectedCategoryId }
  val advisorWelcome = stringResource(R.string.info_market_advisor_welcome)
  val defaultPrompt = stringResource(R.string.prompt_market_ai_default)

  LaunchedEffect(Unit) {
    if (messages.isEmpty()) {
      messages += SkillMarketMessage(fromUser = false, text = advisorWelcome)
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(text = stringResource(R.string.title_skill_market), style = MaterialTheme.typography.titleLarge)
            Text(
              text = stringResource(R.string.info_skill_market_intro),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
      )
    },
    containerColor = Color.Transparent,
  ) { padding ->
    V2Screen(
      modifier =
        Modifier
          .fillMaxSize()
          .padding(padding),
    ) {
      Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        MarketPaneTabs(activePane = activePane, onSelect = { activePane = it })

        if (activePane == MarketPane.Catalog) {
          Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SkillCategoryRail(
              isDark = isDark,
              selectedCategoryId = selectedCategoryId,
              onSelectCategory = { selectedCategoryId = it },
            )

            Column(
              modifier = Modifier.weight(1f).fillMaxSize().verticalScroll(rememberScrollState()),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              V2Card {
                Text(
                  text = stringResource(R.string.label_market_recent_searches),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                  modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  listOf("高转化文案", "短视频脚本", "复购运营", "活动节奏").forEach { keyword ->
                    Box(
                      modifier =
                        Modifier
                          .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(999.dp))
                          .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                      Text(text = keyword, style = MaterialTheme.typography.labelSmall)
                    }
                  }
                }
              }

              V2SectionTitle(text = stringResource(R.string.title_skill_bundles))
              filteredPackages.forEach { item ->
                SkillPackageCard(
                  item = item,
                  selected = item.id == selectedPackageId,
                  onCardClick = {
                    selectedPackageId = item.id
                    selectedSkillIds = item.skills
                    latestRecommendation = null
                    detailTarget = item
                  },
                )
              }

              Spacer(modifier = Modifier.height(24.dp))
            }
          }
        } else {
          SkillAdvisorPane(
            messages = messages,
            chatInput = chatInput,
            onInputChange = { chatInput = it },
            latestRecommendation = latestRecommendation,
            onRecommend = {
              val request = chatInput.trim().ifBlank { defaultPrompt }
              val recommendation =
                buildSkillRecommendation(
                  request = request,
                  selectedPackage = selectedPackage,
                  selectedSkillIds = selectedSkillIds,
                )
              latestRecommendation = recommendation
              messages += SkillMarketMessage(fromUser = true, text = request)
              messages += SkillMarketMessage(fromUser = false, text = buildRecommendationReply(recommendation))
              chatInput = ""
            },
          )
        }
      }
    }
  }

  if (detailTarget != null) {
    val target = detailTarget
    AlertDialog(
      onDismissRequest = { detailTarget = null },
      title = { Text(text = target?.title.orEmpty()) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = target?.subtitle.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = stringResource(R.string.label_trial_token_limit, MARKET_TRIAL_TOKEN_LIMIT),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = (target?.skills ?: emptyList()).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            val item = target ?: return@TextButton
            val selection =
              MarketSuiteSelection(
                bundleId = item.id,
                title = item.title,
                modelTierId = item.modelTierId,
                identityId = item.identityId,
              )
            detailTarget = null
            if (!isAuthenticated) {
              onRequireLogin()
            } else {
              selectedPackageId = item.id
              selectedSkillIds = item.skills
              latestRecommendation = null
              onSelectBundle(selection)
              onStartTrial(selection)
            }
          },
        ) {
          Text(
            text =
              if (isAuthenticated) stringResource(R.string.action_start_trial_chat)
              else stringResource(R.string.action_login_and_start_trial),
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { detailTarget = null }) {
          Text(text = stringResource(R.string.action_cancel))
        }
      },
    )
  }
}

@Composable
private fun MarketPaneTabs(activePane: MarketPane, onSelect: (MarketPane) -> Unit) {
  val shape = RoundedCornerShape(999.dp)
  Row(
    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f), shape).padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    MarketPane.values().forEach { pane ->
      val selected = pane == activePane
      val text =
        when (pane) {
          MarketPane.Catalog -> stringResource(R.string.tab_market_catalog)
          MarketPane.Advisor -> stringResource(R.string.tab_market_advisor)
        }
      Box(
        modifier =
          Modifier
            .weight(1f)
            .background(
              if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else Color.Transparent,
              shape,
            )
            .clickable { onSelect(pane) }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = text,
          style = MaterialTheme.typography.labelLarge,
          color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
      }
    }
  }
}

@Composable
private fun SkillCategoryRail(
  isDark: Boolean,
  selectedCategoryId: String,
  onSelectCategory: (String) -> Unit,
) {
  Card(
    modifier = Modifier.width(92.dp).fillMaxSize(),
    shape = RoundedCornerShape(18.dp),
    border = if (isDark) BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)) else null,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 6.dp else 0.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      MARKET_CATEGORIES.forEach { category ->
        val selected = category.id == selectedCategoryId
        Box(
          modifier =
            Modifier
              .padding(horizontal = 8.dp)
              .fillMaxWidth()
              .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent,
                RoundedCornerShape(12.dp),
              )
              .clickable { onSelectCategory(category.id) }
              .padding(vertical = 10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = category.title,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
          )
        }
      }
    }
  }
}

@Composable
private fun SkillPackageCard(
  item: SkillPackage,
  selected: Boolean,
  onCardClick: () -> Unit,
) {
  Card(
    modifier = Modifier.fillMaxWidth().clickable { onCardClick() },
    shape = RoundedCornerShape(18.dp),
    border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.58f)) else null,
    colors =
      CardDefaults.cardColors(
        containerColor = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f) else MaterialTheme.colorScheme.surface,
      ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
          modifier = Modifier.background(Color(0xFFE55A36), RoundedCornerShape(999.dp)).padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
          Text(text = item.badge, style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
        Text(text = item.meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      Text(text = item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
      Text(text = item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

      Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        item.skills.forEach { skillId ->
          val label = MARKET_SKILLS.firstOrNull { it.id == skillId }?.label ?: skillId
          Box(
            modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(999.dp)).padding(horizontal = 8.dp, vertical = 4.dp),
          ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall)
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.label_market_for_model, item.modelTierId.uppercase(), item.identityId),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = stringResource(R.string.label_market_selection_summary, item.skills.size),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Text(
          text = stringResource(R.string.action_view_details),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SkillAdvisorPane(
  messages: List<SkillMarketMessage>,
  chatInput: String,
  onInputChange: (String) -> Unit,
  latestRecommendation: SkillRecommendation?,
  onRecommend: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    V2Card {
      Text(
        text = stringResource(R.string.title_ai_recommender),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
      )
      Text(
        text = stringResource(R.string.info_ai_recommender_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Column(
        modifier = Modifier.fillMaxWidth().height(220.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        messages.forEach { msg ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start,
          ) {
            Box(
              modifier =
                Modifier
                  .widthIn(max = 300.dp)
                  .background(
                    if (msg.fromUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    else MaterialTheme.colorScheme.surfaceContainerLow,
                    RoundedCornerShape(14.dp),
                  )
                  .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
              Text(text = msg.text, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      }

      TextField(
        value = chatInput,
        onValueChange = onInputChange,
        label = { Text(stringResource(R.string.label_ai_need)) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors =
          TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
          ),
      )

      Button(
        onClick = onRecommend,
        modifier = Modifier.fillMaxWidth(),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
          ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)),
      ) {
        Text(text = stringResource(R.string.action_get_ai_recommendation))
      }
    }

    if (latestRecommendation != null) {
      V2Card {
        Text(
          text = stringResource(R.string.action_apply_recommendation),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = latestRecommendation.skills.joinToString(" · "),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    Spacer(modifier = Modifier.height(24.dp))
  }
}

private fun buildSkillRecommendation(
  request: String,
  selectedPackage: SkillPackage?,
  selectedSkillIds: List<String>,
): SkillRecommendation {
  val normalized = request.lowercase()
  val inferredIdentity =
    when {
      containsAny(normalized, listOf("电商", "转化", "gmv", "商品", "campaign", "conversion")) -> "ecom"
      containsAny(normalized, listOf("短视频", "脚本", "口播", "视频", "creator", "content")) -> "media"
      containsAny(normalized, listOf("报告", "总结", "文档", "写作", "summary", "writing")) -> "docs"
      else -> selectedPackage?.identityId ?: "docs"
    }
  val inferredTier =
    if (containsAny(normalized, listOf("复杂", "深度", "策略", "complex", "deep", "strategy")) || selectedSkillIds.size >= 4) {
      "m2.5"
    } else {
      "m2.1"
    }

  val defaultByIdentity =
    when (inferredIdentity) {
      "ecom" -> listOf("增长策略", "广告文案", "漏斗分析")
      "media" -> listOf("选题挖掘", "开头钩子", "脚本提纲")
      else -> listOf("资料简报", "快速总结", "结构润色")
    }

  val labelMap = MARKET_SKILLS.associate { it.id to it.label }
  val selectedLabels = selectedSkillIds.mapNotNull { labelMap[it] }
  val mergedSkills = (selectedLabels + defaultByIdentity).distinct().take(6)

  val assistantName =
    when (inferredIdentity) {
      "ecom" -> "增长助理"
      "media" -> "内容助理"
      else -> "文档助理"
    }

  return SkillRecommendation(
    assistantName = assistantName,
    modelTierId = inferredTier,
    identityId = inferredIdentity,
    skills = mergedSkills,
  )
}

private fun buildRecommendationReply(recommendation: SkillRecommendation): String {
  val tierText = if (recommendation.modelTierId == "m2.5") "M2.5（高智）" else "M2.1（均衡）"
  val suiteText =
    when (recommendation.identityId) {
      "ecom" -> "电商套件"
      "media" -> "自媒体套件"
      else -> "文书套件"
    }
  val skillsText = recommendation.skills.joinToString("、")
  return "推荐：$tierText + $suiteText\n技能组合：$skillsText\n满意的话可以直接应用创建。"
}

private fun containsAny(text: String, keywords: List<String>): Boolean = keywords.any { text.contains(it) }
