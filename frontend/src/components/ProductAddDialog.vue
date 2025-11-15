<template>
  <el-dialog
    v-model="dialogVisible"
    title="创建新产品"
    width="600px"
    @close="handleClose"
  >
    <el-form :model="productForm" label-width="100px">
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="产品名称">
            <el-input v-model="productForm.name" placeholder="请输入产品名称"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="产品类别">
            <el-input v-model="productForm.category" placeholder="请输入产品类别"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="产品价格">
            <el-input v-model.number="productForm.price" type="number" placeholder="请输入产品价格"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="库存数量">
            <el-input v-model.number="productForm.stock" type="number" placeholder="请输入库存数量"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="产品描述">
            <el-input v-model="productForm.description" type="textarea" placeholder="请输入产品描述"></el-input>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="产品状态">
            <el-switch v-model="productForm.status"></el-switch>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="handleCancel">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script>
import axios from '../utils/axios'

export default {
  name: 'ProductAddDialog',
  props: {
    visible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      productForm: {
        name: '',
        category: '',
        price: 0,
        stock: 0,
        description: '',
        status: true
      }
    }
  },
  computed: {
    dialogVisible: {
      get() {
        return this.visible
      },
      set(val) {
        this.$emit('update:visible', val)
      }
    }
  },
  methods: {
    // 重置表单
    resetForm() {
      this.productForm = {
        name: '',
        category: '',
        price: 0,
        stock: 0,
        description: '',
        status: true
      }
    },
    
    // 提交表单
    async handleSubmit() {
      try {
        const response = await axios.post('/products', this.productForm)
        this.$message.success('产品创建成功')
        this.dialogVisible = false
        this.resetForm()
        this.$emit('productCreated', response)
      } catch (error) {
        this.$message.error('产品创建失败: ' + error.message)
      }
    },
    
    // 取消操作
    handleCancel() {
      this.dialogVisible = false
    },
    
    // 对话框关闭时的处理
    handleClose() {
      this.resetForm()
    }
  },
  watch: {
    visible(newVal) {
      if (newVal) {
        this.resetForm()
      }
    }
  }
}
</script>

<style scoped>
</style>