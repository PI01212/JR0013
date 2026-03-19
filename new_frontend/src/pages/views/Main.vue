<template>
  <div class="main">
    <!-- 顶部横幅 -->
    <div class="banner">
      <div class="banner-content">
        <h1>百千万助农工程</h1>
        <p>融合AI多模态技术，助力农业现代化发展</p>
        <div class="banner-buttons">
          <el-button type="primary" size="large" @click="navigateTo('/product/display')">
            <el-icon><Goods /></el-icon>
            浏览农产品
          </el-button>
          <el-button type="success" size="large" @click="navigateTo('/product/display')">
            <el-icon><List /></el-icon>
            AI智能分析
          </el-button>
        </div>
      </div>
    </div>

    <!-- 农产品推荐 -->
    <div class="product-section">
      <h2 class="section-title">
        <el-icon><Goods /></el-icon>
        优质农产品推荐
      </h2>
      <div class="product-cards">
        <el-card shadow="hover" class="product-card">
          <img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20organic%20vegetables%20farm%20produce&image_size=square" alt="新鲜蔬菜" class="product-image">
          <div class="product-info">
            <h3>有机蔬菜</h3>
            <p>绿色无污染，营养丰富</p>
          </div>
        </el-card>
        <el-card shadow="hover" class="product-card">
          <img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20fruits%20farm%20produce&image_size=square" alt="新鲜水果" class="product-image">
          <div class="product-info">
            <h3>新鲜水果</h3>
            <p>当季水果，口感甜美</p>
          </div>
        </el-card>
        <el-card shadow="hover" class="product-card">
          <img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=organic%20rice%20farm%20produce&image_size=square" alt="有机大米" class="product-image">
          <div class="product-info">
            <h3>有机大米</h3>
            <p>生态种植，口感香糯</p>
          </div>
        </el-card>
      </div>
      <div class="section-footer">
        <el-button type="info" @click="navigateTo('/product/display')">查看更多农产品</el-button>
      </div>
    </div>

    <!-- 助农资讯 -->
    <div class="news-section">
      <h2 class="section-title">
        <el-icon><Reading /></el-icon>
        助农资讯
      </h2>
      <div class="news-list">
        <el-card shadow="hover" class="news-card">
          <h3 class="news-title">2026年中央一号文件：全面推进乡村振兴</h3>
          <p class="news-content">近日，2026年中央一号文件正式发布，明确提出要全面推进乡村振兴，加快农业农村现代化...</p>
          <div class="news-footer">
            <span class="news-date">2026-03-10</span>
            <el-button type="text" size="small">阅读全文</el-button>
          </div>
        </el-card>
        <el-card shadow="hover" class="news-card">
          <h3 class="news-title">AI技术在农业领域的应用前景</h3>
          <p class="news-content">随着人工智能技术的快速发展，AI在农业领域的应用越来越广泛，从智能种植到农产品销售...</p>
          <div class="news-footer">
            <span class="news-date">2026-03-08</span>
            <el-button type="text" size="small">阅读全文</el-button>
          </div>
        </el-card>
        <el-card shadow="hover" class="news-card">
          <h3 class="news-title">农产品电商直播成为新趋势</h3>
          <p class="news-content">近年来，农产品电商直播异军突起，成为助农增收的重要渠道，越来越多的农民通过直播销售农产品...</p>
          <div class="news-footer">
            <span class="news-date">2026-03-05</span>
            <el-button type="text" size="small">阅读全文</el-button>
          </div>
        </el-card>
      </div>
      <div class="section-footer">
        <el-button type="info" @click="navigateTo('/news/display')">查看更多资讯</el-button>
      </div>
    </div>

    <!-- 专家咨询 -->
    <div class="consultation-section">
      <h2 class="section-title">
        <el-icon><Message /></el-icon>
        专家咨询
      </h2>
      <div class="consultation-content">
        <div class="consultation-info">
          <p>遇到农业生产问题？随时向专家咨询，获取专业建议</p>
          <ul class="consultation-features">
            <li><el-icon><Check /></el-icon> 专业农业专家在线解答</li>
            <li><el-icon><Check /></el-icon> 24小时内响应咨询</li>
            <li><el-icon><Check /></el-icon> 支持图文、语音、视频多种咨询方式</li>
            <li><el-icon><Check /></el-icon> 免费咨询服务</li>
          </ul>
          <el-button type="primary" size="large" @click="navigateTo('/consultation/display')">
            <el-icon><Message /></el-icon>
            立即咨询
          </el-button>
        </div>
        <div class="consultation-image">
          <img src="https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=agriculture%20expert%20consulting%20farmer&image_size=landscape_16_9" alt="专家咨询">
        </div>
      </div>
    </div>

    <!-- 数据统计 -->
    <div class="stats-section">
      <h2 class="section-title">
        <el-icon><DataAnalysis /></el-icon>
        助农成效
      </h2>
      <div class="stats-cards">
        <el-card shadow="hover" class="stats-card">
          <div class="stats-icon">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div class="stats-info">
            <div class="stats-number">10,000+</div>
            <div class="stats-label">受益农户</div>
          </div>
        </el-card>
        <el-card shadow="hover" class="stats-card">
          <div class="stats-icon">
            <el-icon><GoodsFilled /></el-icon>
          </div>
          <div class="stats-info">
            <div class="stats-number">500+</div>
            <div class="stats-label">农产品种类</div>
          </div>
        </el-card>
        <el-card shadow="hover" class="stats-card">
          <div class="stats-icon">
            <el-icon><ChatLineRound /></el-icon>
          </div>
          <div class="stats-info">
            <div class="stats-number">5,000+</div>
            <div class="stats-label">专家咨询</div>
          </div>
        </el-card>
        <el-card shadow="hover" class="stats-card">
          <div class="stats-icon">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stats-info">
            <div class="stats-number">¥1000万+</div>
            <div class="stats-label">增收效益</div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import {
  Goods,
  List,
  Cpu,
  Camera,
  Mic,
  DataAnalysis,
  VideoCamera,
  Reading,
  Message,
  Check,
  UserFilled,
  GoodsFilled,
  ChatLineRound,
  Money
} from '@element-plus/icons-vue'

const router = useRouter()

const navigateTo = (path) => {
  router.push(path)
}
</script>

<style scoped>
.main {
  min-height: 100vh;
  background-color: #f5f7fa;
}

/* 顶部横幅 */
.banner {
  background: linear-gradient(135deg, #4CAF50 0%, #2E7D32 100%);
  color: white;
  padding: 100px 0;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.banner-content {
  position: relative;
  z-index: 2;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.banner h1 {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 20px;
}

.banner p {
  font-size: 20px;
  margin-bottom: 40px;
  opacity: 0.9;
}

.banner-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  flex-wrap: wrap;
}

/* 通用 section 样式 */
.ai-section,
.product-section,
.news-section,
.consultation-section,
.stats-section {
  padding: 60px 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.section-title {
  display: flex;
  align-items: center;
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 40px;
  color: #2E7D32;
}

.section-title el-icon {
  margin-right: 10px;
  font-size: 24px;
}

.section-footer {
  text-align: center;
  margin-top: 40px;
}

/* AI技术展示 */
.ai-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

.ai-card {
  transition: transform 0.3s ease;
}

.ai-card:hover {
  transform: translateY(-5px);
}

.card-header {
  display: flex;
  align-items: center;
  font-weight: bold;
}

.card-header el-icon {
  margin-right: 10px;
  color: #4CAF50;
}

.card-content {
  padding: 20px 0;
}

.card-content p {
  margin-bottom: 20px;
  color: #666;
}

.card-button {
  margin-top: 10px;
}

/* 农产品推荐 */
.product-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.product-card {
  transition: transform 0.3s ease;
  overflow: hidden;
}

.product-card:hover {
  transform: translateY(-5px);
}

.product-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 4px 4px 0 0;
}

.product-info {
  padding: 20px;
}

.product-info h3 {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 10px;
  color: #333;
}

.product-info p {
  color: #666;
  margin-bottom: 15px;
}

.product-price {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
  margin-bottom: 15px;
}

.product-button {
  width: 100%;
}

/* 助农资讯 */
.news-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 20px;
}

.news-card {
  transition: transform 0.3s ease;
}

.news-card:hover {
  transform: translateY(-5px);
}

.news-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 15px;
  color: #333;
}

.news-content {
  color: #666;
  margin-bottom: 20px;
  line-height: 1.6;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.news-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}

.news-date {
  color: #999;
  font-size: 14px;
}

/* 专家咨询 */
.consultation-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
  align-items: center;
  background-color: white;
  border-radius: 8px;
  padding: 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.consultation-info h3 {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #2E7D32;
}

.consultation-info p {
  font-size: 16px;
  margin-bottom: 30px;
  color: #666;
}

.consultation-features {
  list-style: none;
  padding: 0;
  margin-bottom: 30px;
}

.consultation-features li {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  color: #333;
}

.consultation-features el-icon {
  margin-right: 10px;
  color: #4CAF50;
}

.consultation-image img {
  width: 100%;
  height: 300px;
  object-fit: cover;
  border-radius: 8px;
}

/* 数据统计 */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.stats-card {
  display: flex;
  align-items: center;
  padding: 30px;
  transition: transform 0.3s ease;
}

.stats-card:hover {
  transform: translateY(-5px);
}

.stats-icon {
  font-size: 48px;
  color: #4CAF50;
  margin-right: 20px;
}

.stats-number {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.stats-label {
  color: #666;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .banner h1 {
    font-size: 36px;
  }

  .banner p {
    font-size: 18px;
  }

  .banner-buttons {
    flex-direction: column;
    align-items: center;
  }

  .section-title {
    font-size: 24px;
  }

  .consultation-content {
    grid-template-columns: 1fr;
    padding: 30px 20px;
  }

  .consultation-image {
    order: -1;
  }

  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }

  .news-list {
    grid-template-columns: 1fr;
  }

  .product-cards {
    grid-template-columns: 1fr;
  }

  .ai-cards {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .banner h1 {
    font-size: 28px;
  }

  .banner p {
    font-size: 16px;
  }

  .stats-cards {
    grid-template-columns: 1fr;
  }
}
</style>