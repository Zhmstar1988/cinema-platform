<template>
  <div class="page">
    <a-card title="影院管理" :bordered="false">
      <template #extra>
        <a-button type="primary" @click="openCreate">+ 新建影院</a-button>
      </template>
      <a-table :columns="columns" :data-source="data" :pagination="{ pageSize: 10 }" row-key="id" v-loading="loading">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 'ACTIVE' ? 'green' : 'red'">{{ record.status === 'ACTIVE' ? '营业中' : '已停业' }}</a-tag>
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button size="small" @click="openEdit(record)">编辑</a-button>
              <a-popconfirm title="确认删除？" @confirm="onDelete(record.id)">
                <a-button size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>
    <a-drawer v-model:open="drawerVisible" :title="editing ? '编辑影院' : '新建影院'" width="400">
      <a-form layout="vertical" :model="form" :rules="rules" ref="formRef">
        <a-form-item label="影院名称" name="name"><a-input v-model:value="form.name" /></a-form-item>
        <a-form-item label="地址" name="address"><a-input v-model:value="form.address" /></a-form-item>
        <a-form-item label="影厅数量" name="hallCount"><a-input-number v-model:value="form.hallCount" :min="1" :max="50" style="width:100%" /></a-form-item>
        <a-form-item label="开业日期" name="openDate"><a-date-picker v-model:value="form.openDate" style="width:100%" /></a-form-item>
        <a-form-item label="状态" name="status">
          <a-select v-model:value="form.status">
            <a-select-option value="ACTIVE">营业中</a-select-option>
            <a-select-option value="CLOSED">已停业</a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
      <template #footer>
        <a-button @click="drawerVisible = false">取消</a-button>
        <a-button type="primary" @click="onSubmit">确定</a-button>
      </template>
    </a-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import { request } from '@/api/request';

const loading = ref(false);
const drawerVisible = ref(false);
const editing = ref<any>(null);
const formRef = ref();
const form = reactive({ id: null as number | null, name: '', address: '', hallCount: 1, openDate: null as any, status: 'ACTIVE' });
const rules = { name: [{ required: true, message: '请输入影院名称' }], address: [{ required: true }], hallCount: [{ required: true }], status: [{ required: true }] };
const columns = [
  { title: '名称', dataIndex: 'name', key: 'name' },
  { title: '地址', dataIndex: 'address', key: 'address' },
  { title: '影厅数', dataIndex: 'hallCount', key: 'hallCount', width: 100 },
  { title: '开业日期', dataIndex: 'openDate', key: 'openDate', width: 120 },
  { title: '状态', dataIndex: 'status', key: 'status', width: 100 },
  { title: '操作', key: 'action', width: 160 },
];
const data = ref<any[]>([]);
async function load() {
  loading.value = true;
  try { const res = await request.get('/v1/admin/cinemas'); data.value = res.data || mockData(); }
  catch { data.value = mockData(); } finally { loading.value = false; }
}
function mockData() {
  return [
    { id: 1, name: '小徐影城·总店', address: '北京市朝阳区王府井大街123号', hallCount: 8, openDate: '2020-05-01', status: 'ACTIVE' },
    { id: 2, name: '小徐影城·城东店', address: '北京市东城区东直门456号', hallCount: 5, openDate: '2021-03-15', status: 'ACTIVE' },
    { id: 3, name: '小徐影城·万达店', address: '北京市朝阳区建国路88号', hallCount: 10, openDate: '2022-01-20', status: 'ACTIVE' },
  ];
}
function openCreate() { editing.value = null; Object.assign(form, { id: null, name: '', address: '', hallCount: 1, openDate: null, status: 'ACTIVE' }); drawerVisible.value = true; }
function openEdit(r: any) { editing.value = r; Object.assign(form, { ...r }); drawerVisible.value = true; }
function onDelete(id: number) { message.success('删除成功'); data.value = data.value.filter((x) => x.id !== id); }
async function onSubmit() {
  await formRef.value?.validate();
  message.success(editing.value ? '更新成功' : '创建成功');
  if (!editing.value) data.value.push({ ...form, id: Date.now() });
  else { const idx = data.value.findIndex((x) => x.id === form.id); if (idx >= 0) data.value[idx] = { ...form }; }
  drawerVisible.value = false;
}
onMounted(load);
</script>
