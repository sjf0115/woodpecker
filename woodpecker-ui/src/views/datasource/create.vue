<template>
  <div class="datasource-create-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="back-btn" @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
        <span>返回</span>
      </div>
      <h2 class="page-title">{{ isEdit ? '编辑' : '创建' }}{{ dataSourceTypeName }}数据源</h2>
    </div>

    <el-card class="form-card">
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="140px"
        class="datasource-form"
      >
        <!-- 基础信息 -->
        <div class="form-section">
          <h3 class="section-title">基础信息</h3>

          <el-form-item label="数据源名称" prop="datasourceName">
            <el-input
              v-model="formData.datasourceName"
              placeholder="数据源名称必须唯一；必须以字母开头，只能包含字母、数字、下划线。"
              maxlength="64"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="数据源描述">
            <el-input
              v-model="formData.datasourceDesc"
              type="textarea"
              :rows="3"
              placeholder="请输入数据源描述"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </div>

        <!-- 连接信息 - 动态渲染 -->
        <div v-if="pluginParams.length > 0" class="form-section">
          <h3 class="section-title">连接信息</h3>

          <template v-for="param in pluginParams" :key="param.field">
            <!-- 条件展示：showWhen 指定的字段取值匹配时才渲染（如 Kerberos 才显示 keytab 三件套） -->
            <template v-if="isParamVisible(param)">
            <!-- 输入框类型 -->
            <el-form-item
              v-if="param.type === 'input'"
              :label="param.title"
              :prop="`config.${param.field}`"
              :rules="buildValidationRules(param)"
            >
              <el-input
                v-model="formData.config[param.field]"
                :placeholder="getPlaceholder(param)"
                :type="getInputType(param)"
                :show-password="isPasswordField(param)"
                clearable
              />
            </el-form-item>

            <!-- 文本域类型 -->
            <el-form-item
              v-else-if="param.type === 'textarea'"
              :label="param.title"
              :prop="`config.${param.field}`"
              :rules="buildValidationRules(param)"
            >
              <el-input
                v-model="formData.config[param.field]"
                type="textarea"
                :rows="getTextareaRows(param)"
                :placeholder="getPlaceholder(param)"
                clearable
              />
            </el-form-item>

            <!-- 选择框类型 -->
            <el-form-item
              v-else-if="param.type === 'select'"
              :label="param.title"
              :prop="`config.${param.field}`"
              :rules="buildValidationRules(param)"
            >
              <el-select
                v-model="formData.config[param.field]"
                :placeholder="getPlaceholder(param)"
                clearable
                style="width: 100%"
              >
                <el-option
                  v-for="option in param.options"
                  :key="String(option.value)"
                  :label="option.label"
                  :value="option.value"
                />
              </el-select>
            </el-form-item>

            <!-- 单选框类型 -->
            <el-form-item
              v-else-if="param.type === 'radio'"
              :label="param.title"
              :prop="`config.${param.field}`"
              :rules="buildValidationRules(param)"
            >
              <el-radio-group v-model="formData.config[param.field]">
                <el-radio v-for="option in param.options" :key="String(option.value)" :value="option.value">
                  {{ option.label }}
                </el-radio>
              </el-radio-group>
            </el-form-item>

            <!-- 开关类型 -->
            <el-form-item
              v-else-if="param.type === 'checkbox'"
              :label="param.title"
              :prop="`config.${param.field}`"
            >
              <el-switch v-model="formData.config[param.field]" :active-value="true" :inactive-value="false" />
            </el-form-item>

            <!-- 级联选择类型 -->
            <el-form-item
              v-else-if="param.type === 'cascader'"
              :label="param.title"
              :prop="`config.${param.field}`"
              :rules="buildValidationRules(param)"
            >
              <el-cascader
                v-model="formData.config[param.field]"
                :options="param.options as any"
                :placeholder="getPlaceholder(param)"
                clearable
                style="width: 100%"
              />
            </el-form-item>

            <!-- 默认输入框（未知类型） -->
            <el-form-item
              v-else
              :label="param.title"
              :prop="`config.${param.field}`"
              :rules="buildValidationRules(param)"
            >
              <el-input v-model="formData.config[param.field]" :placeholder="getPlaceholder(param)" clearable />
            </el-form-item>
            </template>
          </template>
        </div>

        <!-- 加载中 -->
        <el-skeleton v-else-if="loadingConfig" :rows="4" animated />

        <!-- 空状态 -->
        <el-empty v-else description="暂无配置信息" />
      </el-form>

      <!-- 操作按钮 -->
      <div class="form-actions">
        <el-button @click="handleBack">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          {{ isEdit ? '保存' : '创建' }}
        </el-button>
        <el-button type="success" :loading="testing" @click="handleTestConnection">测试连接</el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import type { PluginParam, DataSourceRequest } from '@/types/datasource'
import { dataSourceApi, dataSourceTypeApi } from '@/api/datasource'

const route = useRoute()
const router = useRouter()

// 是否编辑模式
const isEdit = computed(() => !!route.params.id)

// 数据源类型（创建模式从 URL query 获取，编辑模式从详情获取）
const dataSourceType = ref('')
const dataSourceTypeName = ref('')

// 数据源业务ID（编辑模式）
const datasourceId = computed(() => route.params.id as string)

const formRef = ref<FormInstance>()
const submitting = ref(false)
const testing = ref(false)
const loadingConfig = ref(false)

// 插件参数列表（动态表单配置）
const pluginParams = ref<PluginParam[]>([])

// 表单数据（鉴权已移除，不含负责人/用户选择）
const formData = reactive<{
  datasourceName: string
  datasourceDesc: string
  config: Record<string, any>
}>({
  datasourceName: '',
  datasourceDesc: '',
  config: {},
})

// config 工具函数
const configUtils = {
  parse(config: string | undefined): Record<string, any> {
    if (!config) return {}
    try {
      return JSON.parse(config)
    } catch (e) {
      console.error('解析 config 失败:', e)
      return {}
    }
  },
  stringify(config: Record<string, any>): string {
    return JSON.stringify(config)
  },
}

// 表单校验规则
const formRules = reactive<FormRules>({
  datasourceName: [
    { required: true, message: '请输入数据源名称', trigger: 'blur' },
    {
      pattern: /^[a-zA-Z][a-zA-Z0-9_]*$/,
      message: '必须以字母开头，只能包含字母、数字、下划线',
      trigger: 'blur',
    },
    { min: 2, max: 64, message: '长度在 2 到 64 个字符', trigger: 'blur' },
  ],
})

// 获取数据源类型配置（动态表单）
const fetchDataSourceConfig = async () => {
  if (!dataSourceType.value) {
    ElMessage.error('未指定数据源类型')
    return
  }
  loadingConfig.value = true
  try {
    const res = await dataSourceTypeApi.getConfig(dataSourceType.value)
    let configData: any = res.data.data
    // 后端返回的是 JSON 字符串，需要解析
    if (typeof configData === 'string') {
      try {
        configData = JSON.parse(configData)
      } catch (e) {
        console.error('解析配置数据失败:', e)
        ElMessage.error('配置数据格式错误')
        return
      }
    }
    if (configData && Array.isArray(configData)) {
      pluginParams.value = configData as PluginParam[]
      dataSourceTypeName.value = dataSourceType.value?.toUpperCase() || ''
      // 兼容旧数据：已填 keytab 但未存 auth_type 时，回填为 Kerberos 以展示对应字段
      if (formData.config['auth_type'] === undefined && formData.config['keytab_file']) {
        formData.config['auth_type'] = 'kerberos'
      }
      // 初始化配置项默认值
      configData.forEach((param: PluginParam) => {
        if (formData.config[param.field] === undefined) {
          formData.config[param.field] = param.value ?? ''
        }
      })
    } else {
      ElMessage.error('获取数据源配置失败')
    }
  } catch (error) {
    console.error('获取数据源配置失败:', error)
  } finally {
    loadingConfig.value = false
  }
}

// 获取数据源详情（编辑模式）
const fetchDataSourceDetail = async () => {
  if (!isEdit.value || !datasourceId.value) return
  try {
    const res = await dataSourceApi.getDetail(datasourceId.value)
    const data = res.data.data
    if (!data) {
      ElMessage.error('数据源不存在')
      return
    }
    // 设置数据源类型（用于加载配置）
    dataSourceType.value = data.datasourceType || ''
    // 回填表单数据（camelCase）
    formData.datasourceName = data.datasourceName
    formData.datasourceDesc = data.datasourceDesc || ''
    // 解析 config 并回填
    Object.assign(formData.config, configUtils.parse(data.config))
    // 加载配置表单
    await fetchDataSourceConfig()
  } catch (error) {
    console.error('获取数据源详情失败:', error)
  }
}

// 构建验证规则
const buildValidationRules = (param: PluginParam) => {
  const rules: any[] = []
  if (param.validate) {
    param.validate.forEach((v) => {
      rules.push({
        required: v.required,
        message: v.message || `请输入${param.title}`,
        trigger: v.trigger || 'blur',
        min: v.min,
        max: v.max,
        pattern: v.pattern ? new RegExp(v.pattern) : undefined,
      })
    })
  }
  return rules
}

const getPlaceholder = (param: PluginParam) => {
  if (param.props && param.props.placeholder) return param.props.placeholder
  return `请输入${param.title}`
}

const getInputType = (param: PluginParam) => {
  if (param.props && param.props.type) return param.props.type
  return 'text'
}

// 判断是否为密码字段：woodpecker JDBC 的 password 字段 props.type 为 text，
// 故同时按字段名判断，保证密码输入框脱敏。
const isPasswordField = (param: PluginParam) => {
  return param.field === 'password' || getInputType(param) === 'password'
}

const getTextareaRows = (param: PluginParam) => {
  if (param.props && param.props.rows) return param.props.rows
  return 3
}

// 条件展示判断：无 showWhen 始终展示；有则要求指定字段取值完全匹配
const isParamVisible = (param: PluginParam): boolean => {
  if (!param.showWhen) return true
  return formData.config[param.showWhen.field] === param.showWhen.value
}

// 构建提交用的 config：剔除当前隐藏字段的值，避免残留（如切回无认证后遗留 keytab）
const buildConfigPayload = (): Record<string, any> => {
  const config = { ...formData.config }
  pluginParams.value.forEach((param) => {
    if (!isParamVisible(param)) {
      delete config[param.field]
    }
  })
  return config
}

const handleBack = () => router.back()

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const params: DataSourceRequest = {
        datasourceName: formData.datasourceName,
        datasourceDesc: formData.datasourceDesc,
        datasourceType: dataSourceType.value,
        config: configUtils.stringify(buildConfigPayload()),
      }
      if (isEdit.value) {
        await dataSourceApi.update(datasourceId.value, params)
      } else {
        await dataSourceApi.create(params)
      }
      ElMessage.success(isEdit.value ? '保存成功' : '创建成功')
      router.push('/datasource')
    } catch (error) {
      console.error('保存失败:', error)
    } finally {
      submitting.value = false
    }
  })
}

// 测试连接
const handleTestConnection = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    ElMessage.warning('请完善表单信息后再测试连接')
    return
  }
  testing.value = true
  try {
    const res = await dataSourceApi.testConnection({
      type: dataSourceType.value,
      dataSourceParam: JSON.stringify(buildConfigPayload()),
    })
    // 响应拦截器已对 code!==200 统一报错并 reject，此处成功即提示
    ElMessage.success(res.data.data || '连接成功')
  } catch (error) {
    console.error('测试连接失败:', error)
  } finally {
    testing.value = false
  }
}

onMounted(() => {
  if (isEdit.value) {
    // 编辑模式：先获取详情，详情中会加载配置
    fetchDataSourceDetail()
  } else {
    // 创建模式：从 URL 获取类型并加载配置
    const typeFromQuery = route.query.type as string
    if (typeFromQuery) {
      dataSourceType.value = typeFromQuery
      fetchDataSourceConfig()
    }
  }
})
</script>

<style scoped lang="scss">
.datasource-create-page {
  padding: 20px;

  .page-header {
    display: flex;
    align-items: center;
    margin-bottom: 20px;

    .back-btn {
      display: flex;
      align-items: center;
      gap: 4px;
      color: #606266;
      cursor: pointer;
      margin-right: 16px;
      padding: 6px 12px;
      border-radius: 4px;
      transition: all 0.3s;

      &:hover {
        background-color: #f5f7fa;
        color: #409eff;
      }
    }

    .page-title {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      margin: 0;
    }
  }

  .form-card {
    .datasource-form {
      max-width: 800px;
    }

    .form-section {
      margin-bottom: 30px;

      .section-title {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 20px;
        padding-bottom: 10px;
        border-bottom: 1px solid #ebeef5;
        display: flex;
        align-items: center;
      }
    }

    .form-actions {
      margin-top: 30px;
      padding-top: 20px;
      border-top: 1px solid #ebeef5;
      display: flex;
      justify-content: center;
      gap: 16px;
    }
  }
}
</style>
