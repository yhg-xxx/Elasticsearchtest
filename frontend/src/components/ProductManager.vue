<template>
  <div class="product-manager">
    <h1>产品管理系统</h1>
    
    <!-- 添加产品按钮 -->
    <div class="add-button-container">
      <el-button type="primary" @click="openAddDialog">添加产品</el-button>
    </div>

    <!-- 搜索功能 -->
    <el-card class="search-section">
      <template #header>
        <div class="card-header">
          <span>搜索产品</span>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-input v-model="searchForm.name" placeholder="按名称搜索" suffix-icon="el-icon-search">
            <template #append>
              <el-button @click="searchByName">搜索</el-button>
            </template>
          </el-input>
        </el-col>
        <el-col :span="6">
          <el-input v-model="searchForm.category" placeholder="按类别搜索" suffix-icon="el-icon-search">
            <template #append>
              <el-button @click="searchByCategory">搜索</el-button>
            </template>
          </el-input>
        </el-col>
        <el-col :span="12">
          <el-input-group compact>
            <el-input v-model.number="searchForm.minPrice" placeholder="最低价格" type="number" style="width: 30%"></el-input>
            <el-input style="width: 10%; text-align: center; border-left: 0; pointer-events: none; background-color: #f5f7fa;">
              <template #prepend>-</template>
            </el-input>
            <el-input v-model.number="searchForm.maxPrice" placeholder="最高价格" type="number" style="width: 30%; border-left: 0;"></el-input>
            <el-button type="primary" @click="searchByPriceRange" style="width: 30%; border-left: 0;">按价格搜索</el-button>
          </el-input-group>
        </el-col>
      </el-row>
      <el-row :gutter="20" style="margin-top: 10px;">
        <el-col :span="6">
          <el-select v-model="searchForm.status" placeholder="按状态筛选">
            <el-option label="启用" :value="true"></el-option>
            <el-option label="禁用" :value="false"></el-option>
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-button @click="searchByStatus" type="primary">按状态筛选</el-button>
        </el-col>
        <el-col :span="4">
          <el-button @click="getAllProducts">查看全部</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 产品列表 -->
    <el-card class="product-list">
      <template #header>
        <div class="card-header">
          <span>产品列表</span>
        </div>
      </template>
      <el-table :data="products" style="width: 100%">
        <el-table-column prop="id" label="产品ID" width="180"></el-table-column>
        <el-table-column prop="name" label="产品名称"></el-table-column>
        <el-table-column prop="category" label="产品类别"></el-table-column>
        <el-table-column prop="price" label="产品价格" width="120">
          <template #default="scope">¥{{ scope.row.price }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存数量" width="120"></el-table-column>
        <el-table-column prop="status" label="产品状态" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.status ? 'success' : 'danger'">
              {{ scope.row.status ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" @click="viewProduct(scope.row.id)">查看</el-button>
            <el-button type="danger" @click="deleteProduct(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination" style="margin-top: 20px;">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        ></el-pagination>
      </div>
    </el-card>

    <!-- 产品详情对话框 -->
    <el-dialog v-model="dialogVisible" title="产品详情" width="600px">
      <el-form v-if="currentProduct" label-width="100px" :model="currentProduct" disabled>
        <el-form-item label="产品ID">{{ currentProduct.id }}</el-form-item>
        <el-form-item label="产品名称">{{ currentProduct.name }}</el-form-item>
        <el-form-item label="产品类别">{{ currentProduct.category }}</el-form-item>
        <el-form-item label="产品价格">¥{{ currentProduct.price }}</el-form-item>
        <el-form-item label="库存数量">{{ currentProduct.stock }}</el-form-item>
        <el-form-item label="产品状态">
          <el-tag :type="currentProduct.status ? 'success' : 'danger'">
            {{ currentProduct.status ? '启用' : '禁用' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="产品描述" :label-position="'top'">
          <div style="min-height: 80px;">{{ currentProduct.description }}</div>
        </el-form-item>
        <el-form-item label="创建时间">{{ currentProduct.createTime }}</el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <!-- 产品添加对话框 -->
    <product-add-dialog
      v-model:visible="addDialogVisible"
      @product-created="handleProductCreated"
    ></product-add-dialog>
  </div>
</template>

<script>
import axios from '../utils/axios'

import ProductAddDialog from './ProductAddDialog.vue'

export default {
  name: 'ProductManager',
  components: {
    ProductAddDialog
  },
  data() {
    return {
      searchForm: {
        name: '',
        category: '',
        minPrice: null,
        maxPrice: null,
        status: null
      },
      products: [],
      currentProduct: null,
      dialogVisible: false,
      addDialogVisible: false,
      currentPage: 1,
      pageSize: 10,
      total: 0
    }
  },
  mounted() {
    this.getAllProducts()
  },
  methods: {
    // 打开添加对话框
    openAddDialog() {
      this.addDialogVisible = true
    },
    
    // 处理产品创建成功
    handleProductCreated() {
      this.getAllProducts()
    },
    
    // 获取所有产品
    async getAllProducts() {
      try {
        const response = await axios.get('/products')
        this.products = response
        this.total = response.length
      } catch (error) {
        this.$message.error('获取产品列表失败: ' + error.message)
      }
    },
    
    // 查看单个产品
    async viewProduct(id) {
      try {
        const response = await axios.get(`/products/${id}`)
        this.currentProduct = response
        this.dialogVisible = true
      } catch (error) {
        this.$message.error('获取产品详情失败: ' + error.message)
      }
    },
    
    // 删除产品
    async deleteProduct(id) {
      try {
        await this.$confirm('确定要删除这个产品吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        await axios.delete(`/products/${id}`)
        this.$message.success('产品删除成功')
        this.getAllProducts()
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('产品删除失败: ' + error.message)
        }
      }
    },
    
    // 按名称搜索
    async searchByName() {
      if (!this.searchForm.name) {
        this.$message.warning('请输入搜索名称')
        return
      }
      try {
        const response = await axios.get(`/products/search/name?name=${encodeURIComponent(this.searchForm.name)}`)
        this.products = response
        this.total = response.length
      } catch (error) {
        this.$message.error('搜索失败: ' + error.message)
      }
    },
    
    // 按类别搜索
    async searchByCategory() {
      if (!this.searchForm.category) {
        this.$message.warning('请输入搜索类别')
        return
      }
      try {
        const response = await axios.get(`/products/search/category?category=${encodeURIComponent(this.searchForm.category)}`)
        this.products = response
        this.total = response.length
      } catch (error) {
        this.$message.error('搜索失败: ' + error.message)
      }
    },
    
    // 按价格范围搜索
    async searchByPriceRange() {
      if (this.searchForm.minPrice === null || this.searchForm.maxPrice === null) {
        this.$message.warning('请输入价格范围')
        return
      }
      try {
        const response = await axios.get(`/products/search/price?minPrice=${this.searchForm.minPrice}&maxPrice=${this.searchForm.maxPrice}`)
        this.products = response
        this.total = response.length
      } catch (error) {
        this.$message.error('搜索失败: ' + error.message)
      }
    },
    
    // 按状态搜索
    async searchByStatus() {
      if (this.searchForm.status === null) {
        this.$message.warning('请选择状态')
        return
      }
      try {
        const response = await axios.get(`/products/search/status?status=${this.searchForm.status}`)
        this.products = response
        this.total = response.length
      } catch (error) {
        this.$message.error('搜索失败: ' + error.message)
      }
    },
    
    // 分页相关
    handleSizeChange(val) {
      this.pageSize = val
    },
    
    handleCurrentChange(val) {
      this.currentPage = val
    }
  }
}
</script>

<style scoped>
.product-manager {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.product-manager h1 {
  text-align: center;
  margin-bottom: 30px;
  color: #303133;
}

.add-button-container {
  margin-bottom: 20px;
  text-align: right;
}

.search-section,
.product-list {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  display: flex;
  justify-content: flex-end;
}
</style>