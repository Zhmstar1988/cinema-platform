{{- define "cinema.fullname" -}}
{{- if .Values.fullnameOverride }}{{ .Values.fullnameOverride }}
{{- else }}{{ .Release.Name }}-cinema
{{- end -}}
{{- end -}}

{{- define "cinema.chart" -}}
{{- printf "%s-%s" .Chart.Name .Chart.Version | replace "+" "_" | trunc 63 | trimSuffix "-" }}
{{- end -}}

{{- define "cinema.image" -}}
{{- printf "%s/%s:%s" .Values.global.imageRegistry .service.image .Values.global.imageTag }}
{{- end -}}

{{- define "cinema.labels" -}}
app.kubernetes.io/name: cinema-platform
app.kubernetes.io/instance: {{ .Release.Name }}
app.kubernetes.io/version: {{ .Values.global.imageTag }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
helm.sh/chart: {{ include "cinema.chart" . }}
team: commerce
{{- end -}}

{{- define "cinema.serviceLabels" -}}
cinema: service
app.kubernetes.io/component: {{ .service.name }}
{{- end -}}
