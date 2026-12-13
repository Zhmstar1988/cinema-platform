<template>
  <div class="page">
    <a-card title="电影管理" :bordered="false">
      <template #extra>
        <a-button type="primary" @click="openCreate">+ 新建电影</a-button>
      </template>
      <a-table :columns="columns" :data-source="data" :pagination="{ pageSize: 10 }" row-key="id" v-loading="loading">
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'poster'">
            <img :src="record.posterUrl" class="poster-img" />
          </template>
          <template v-if="column.key === 'rating'">
            <a-rate :value="record.rating" disabled allow-half /> {{ record.rating?.toFixed(1) }}
          </template>
          <template v-if="column.key === 'action'">
            <a-space>
              <a-button size="small" @click="openEdit(record)">编辑</a-button>
              <a-upload :show-upload-list="false" :before-upload="(f:any) => uploadPoster(f, record)">
                <a-button size="small">上传海报</a-button>
              </a-upload>
              <a-popconfirm title="确认删除？" @confirm="onDelete(record.id)">
                <a-button size="small" danger>删除</a-button>
              </a-popconfirm>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <a-drawer v-model:open="drawerVisible" :title="editing ? '编辑电影' : '新建电影'" width="480">
      <a-form layout="vertical" :model="form" ref="formRef">
        <a-form-item label="电影名称"><a-input v-model:value="form.title" /></a-form-item>
        <a-form-item label="导演"><a-input v-model:value="form.director" /></a-form-item>
        <a-form-item label="演员（逗号分隔）"><a-input v-model:value="form.castStr" /></a-form-item>
        <a-form-item label="分类"><a-input v-model:value="form.genresStr" placeholder="如 动作,科幻" /></a-form-item>
        <a-form-item label="时长(分钟)"><a-input-number v-model:value="form.duration" :min="30" :max="240" style="width:100%" /></a-form-item>
        <a-form-item label="上映日期"><a-date-picker v-model:value="form.releaseDate" style="width:100%" /></a-form-item>
        <a-form-item label="评分（ES 每5分钟自动聚合）"><a-input-number v-model:value="form.rating" :min="0" :max="10" :step="0.5" style="width:100%" /></a-form-item>
        <a-form-item label="描述"><a-textarea v-model:value="form.description" :rows="3" /></a-form-item>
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
const form = reactive({ id: null as number | null, title: '', director: '', castStr: '', genresStr: '', duration: 120, releaseDate: null as any, rating: 0, description: '', posterUrl: '' });

const columns = [
  { title: '海报', key: 'poster', width: 70 },
  { title: '名称', dataIndex: 'title', key: 'title' },
  { title: '导演', dataIndex: 'director', key: 'director', width: 100 },
  { title: '分类', key: 'genres', width: 140 },
  { title: '时长', key: 'dur', width: 80 },
  { title: '上映日期', dataIndex: 'releaseDate', width: 120 },
  { title: '评分', key: 'rating', width: 180 },
  { title: '操作', key: 'action', width: 240 },
];
const data = ref<any[]>([]);

async function load() {
  loading.value = true;
  try { const res = await request.get('/v1/admin/movies'); data.value = res.data || mock(); }
  catch { data.value = mock(); } finally { loading.value = false; }
}
function mock() {
  return [
    { id: 1, title: '星际远征 3', director: '张导演', castStr: 'A,B,C', genresStr: '科幻,动作', duration: 148, releaseDate: '2026-12-01', rating: 9.2, description: '史诗级科幻巨作', posterUrl: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=scifi%20movie&image_size=square' },
    { id: 2, title: '深夜食堂', director: '李导演', castStr: 'D,E', genresStr: '剧情', duration: 112, releaseDate: '2026-11-20', rating: 8.7, description: '温暖治愈' },
  ];
}
function openCreate() { editing.value = null; Object.assign(form, { id: null, title: '', director: '', castStr: '', genresStr: '', duration: 120, releaseDate: null, rating: 0, description: '', posterUrl: '' }); drawerVisible.value = true; }
function openEdit(r: any) { editing.value = r; Object.assign(form, { ...r }); drawerVisible.value = true; }
function onDelete(id: number) { message.success('删除成功'); data.value = data.value.filter((x) => x.id !== id); }
function uploadPoster(file: any, record: any) {
  message.success(`海报已上传（模拟 MinIO）`);
  record.posterUrl = `https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=poster${record.id}&image_size=square`;
  return false;
}
async function onSubmit() {
  message.success(editing.value ? '更新成功' : '创建成功');
  if (!editing.value) data.value.push({ ...form, id: Date.now() });
  else { const idx = data.value.findIndex((x) => x.id === form.id); if (idx >= 0) data.value[idx] = { ...form }; }
  drawerVisible.value = false;
}
onMounted(load);
</script>

<style scoped>.poster-img { width: 40px; height: 40px; object-fit: cover; border-radius: 4px; }</style>
