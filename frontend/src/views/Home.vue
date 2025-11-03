<script setup>
import { ref, onMounted, computed } from 'vue';
import { useI18n } from 'vue-i18n'; 

const { t, locale } = useI18n();

const org = ref('spring-projects');
const limit = ref(5);
const sort = ref('stars');
const repos = ref([]);
const isLoading = ref(false);
const error = ref(null);
const searchAttempted = ref(false);

const BASE_URL = '/api/org/';

const availableLocales = [
  { title: 'English', value: 'en' },
  { title: 'Polski', value: 'pl' },
  { title: 'Русский', value: 'ru' },
];

const translatedSortOptions = computed(() => [
  { title: t('sort.stars'), value: 'stars' },
  { title: t('sort.updated'), value: 'updated' },
]);

const languageColors = {
  'Java': 'brown', 'JavaScript': 'yellow-darken-2', 'TypeScript': 'blue-darken-4', 
  'Python': 'blue-grey-darken-1', 'HTML': 'deep-orange', 'CSS': 'purple-darken-1',
  'Go': 'cyan-darken-3', 'C++': 'pink-darken-2', 'C#': 'green-darken-4'
};

const getLanguageColor = (lang) => languageColors[lang] || 'grey';

const formatDate = (dateString) => {
  if (!dateString) return 'N/A';
  try {
    const date = new Date(dateString);
    const currentLocale = locale.value === 'ru' ? 'ru-RU' : 'en-US';
    return date.toLocaleDateString(currentLocale, { 
      year: 'numeric', month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' 
    });
  } catch (e) {
    return dateString.substring(0, 10);
  }
};

const formatNumber = (num) => num?.toLocaleString('en-US') ?? 0;

const fetchRepositories = async () => {
  if (!org.value) {
    error.value = t('errors.org_required');
    return;
  }
  
  isLoading.value = true;
  error.value = null;
  repos.value = [];
  searchAttempted.value = true;
  
  const url = `${BASE_URL}${org.value}/repos?limit=${limit.value}&sort=${sort.value}`;
  
  try {
    const response = await fetch(url);
    if (!response.ok) {
      const errorBody = await response.json();
      let message = t('errors.api_unknown', { status: response.status });

      if (response.status === 404) {
        message = t('errors.org_not_found', { orgName: org.value });
      } else if (errorBody.message) {
        message = errorBody.message;
      }
      throw new Error(message);
    }

    const data = await response.json();
    repos.value = data;

  } catch (e) {
    console.error('Fetch error:', e);
    error.value = e.message.includes('Failed to fetch') 
      ? t('errors.backend_unreachable')
      : e.message;
  } finally {
    isLoading.value = false;
  }
};

onMounted(() => {
  fetchRepositories();
});
</script>

<template>
  <v-container style="max-width: 900px;">
    <v-card class="pa-6 pa-md-10 elevation-8 rounded-xl">
      
      <div class="d-flex justify-end mb-4">
        <v-select
          v-model="locale"
          :items="availableLocales"
          label="Language"
          item-title="title"
          item-value="value"
          variant="outlined"
          density="compact"
          hide-details
          style="max-width: 150px;"
        />
      </div>
      
      <h1 class="text-h4 text-md-h3 font-weight-bold mb-4 border-b pb-3">
        {{ t('app_title') }}
      </h1>
      <p class="text-subtitle-1 mb-8 text-medium-emphasis">
        {{ t('app_description') }}
      </p>

      <v-row class="mb-4" align="end">
        <v-col cols="12" md="5">
          <v-text-field
            v-model="org"
            :label="t('labels.org')"
            variant="outlined"
            density="compact"
            clearable
            @keydown.enter="fetchRepositories"
            hide-details
          />
        </v-col>

        <v-col cols="6" md="3">
          <v-text-field
            v-model.number="limit"
            :label="t('labels.limit')"
            variant="outlined"
            density="compact"
            type="number"
            min="1"
            max="20"
            hide-details
          />
        </v-col>

        <v-col cols="6" md="4">
          <v-select
            v-model="sort"
            :label="t('labels.sort')"
            :items="translatedSortOptions"
            item-title="title"
            item-value="value"
            variant="outlined"
            density="compact"
            hide-details
          />
        </v-col>
      </v-row>

      <v-btn
        :loading="isLoading"
        :disabled="!org"
        color="primary"
        size="large"
        block
        @click="fetchRepositories"
        class="mb-6 font-weight-bold"
      >
        {{ t('button.search') }}
      </v-btn>

      <v-alert
        v-if="error"
        type="error"
        icon="mdi-alert-circle-outline"
        class="mb-6"
        variant="tonal"
      >
        <strong class="font-weight-bold">{{ t('labels.error') }}</strong> {{ error }}
      </v-alert>

      <v-alert
        v-if="!isLoading && repos.length === 0 && searchAttempted && !error"
        type="warning"
        icon="mdi-information-outline"
        class="mb-6"
        variant="tonal"
      >
        <strong class="font-weight-bold">{{ t('labels.no_results') }}</strong>
        {{ t('info.no_results') }}
      </v-alert>

      <div v-if="repos.length > 0">
        <h2 class="text-h5 font-weight-medium text-grey-darken-3 mb-4 mt-6">
          {{ t('titles.results', { count: repos.length, orgName: org }) }}
        </h2>
        
        <v-row>
          <v-col 
            v-for="repo in repos" 
            :key="repo.name" 
            cols="12"
          >
            <v-card 
              :href="repo.htmlUrl" 
              target="_blank"
              class="pa-4 rounded-lg" 
              variant="outlined" 
              hover
            >
              <v-card-title class="text-subtitle-1 font-weight-bold pa-0 mb-1 text-blue-darken-2">
                {{ repo.name }}
              </v-card-title>
              <v-card-text class="text-body-2 text-medium-emphasis pa-0 mb-3">
                {{ repo.description || t('repo.no_description') }}
              </v-card-text>
              
              <div class="d-flex flex-wrap align-center text-caption text-medium-emphasis">
                <v-chip
                  v-if="repo.language"
                  :color="getLanguageColor(repo.language)"
                  size="small"
                  class="mr-3"
                  variant="tonal"
                >
                  <v-icon start icon="mdi-code-braces" />
                  {{ repo.language }}
                </v-chip>
                
                <div class="mr-3">
                  <v-icon size="small" icon="mdi-star" />
                  {{ formatNumber(repo.stars) }}
                </div>
                
                <div class="mr-3">
                  <v-icon size="small" icon="mdi-source-fork" />
                  {{ formatNumber(repo.forks) }}
                </div>
                
                <div class="mr-3">
                  <v-icon size="small" icon="mdi-update" />
                  {{ t('labels.updated_at') }} {{ formatDate(repo.updatedAt) }}
                </div>
              </div>
            </v-card>
          </v-col>
        </v-row>
      </div>
    </v-card>
  </v-container>
</template>

<style scoped>
</style>
