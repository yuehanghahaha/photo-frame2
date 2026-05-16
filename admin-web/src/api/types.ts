export type FrameTemplate = {
  id: number;
  code: string;
  name: string;
  description?: string;
  categoryCode: string;
  tagsJson?: string;
  coverUrl?: string;
  previewUrl?: string;
  status: string;
  hotMode?: string;
  hotScore: number;
  sortOrder?: number;
  manualHot: boolean;
  usageCount: number;
  favoriteCount: number;
  updatedAt?: string;
};

export type FrameTemplateVersion = {
  id: number;
  templateId: number;
  versionNo: number;
  schemaVersion: number;
  templateJson: string;
  controlsJson?: string;
  compatibilityJson?: string;
  status: string;
  createdAt?: string;
};

export type AppConfig = {
  configKey: string;
  configValue: string;
  valueType: string;
  description?: string;
  visibleToClient: boolean;
  updatedAt?: string;
};

export type LearningCategory = {
  id: number;
  code: string;
  name: string;
  status: string;
};

export type LearningArticle = {
  id: number;
  categoryId: number;
  title: string;
  summary?: string;
  status: string;
  reviewStatus: string;
  viewCount: number;
  likeCount: number;
  favoriteCount: number;
  updatedAt?: string;
};

export type CommunityPost = {
  id: number;
  userId: number;
  content?: string;
  postType: string;
  feedVisibility: string;
  status: string;
  likeCount: number;
  favoriteCount: number;
  commentCount: number;
  viewCount: number;
  reportCount: number;
  hotScore: number;
  publishedAt?: string;
  updatedAt?: string;
};

export type PostComment = {
  id: number;
  postId: number;
  userId: number;
  content: string;
  status: string;
  likeCount: number;
  reportCount: number;
  createdAt?: string;
};

export type Report = {
  id: number;
  reporterId: number;
  targetType: string;
  targetId: number;
  reason: string;
  description?: string;
  status: string;
  handledAt?: string;
  createdAt?: string;
};

export type User = {
  id: number;
  nickname: string;
  phone?: string;
  status: string;
  userType: string;
  eliteStatus: string;
  creatorStatus: string;
  membershipLevel: string;
  forcePoints: number;
  forceLevel: number;
  postCount: number;
  learningArticleCount: number;
  createdAt?: string;
  updatedAt?: string;
};

export type ExportEvent = {
  id: number;
  userId: number;
  templateId?: number;
  inputFormat: string;
  outputFormat: string;
  jpegQuality?: number;
  batchSize: number;
  batchIndex: number;
  success: boolean;
  errorCode?: string;
  durationMs?: number;
  appVersion?: string;
  deviceModel?: string;
  createdAt?: string;
};

export type OssFile = {
  id: number;
  ownerUserId?: number;
  bizType: string;
  bucketName: string;
  objectKey: string;
  publicUrl?: string;
  contentType: string;
  fileSize: number;
  status: string;
  scanStatus: string;
  extensionJson?: string;
  createdAt?: string;
};

export type AdminRole = {
  id: number;
  code: string;
  name: string;
  description?: string;
  permissionsJson: string;
  status: string;
  createdAt?: string;
  updatedAt?: string;
};

export type AdminAccount = {
  id: number;
  username: string;
  displayName: string;
  avatarUrl?: string;
  status: string;
  lastLoginAt?: string;
  lastLoginIp?: string;
  mfaEnabled: boolean;
  createdAt?: string;
  updatedAt?: string;
};

export type AdminAuditLog = {
  id: number;
  adminId: number;
  action: string;
  targetType?: string;
  targetId?: number;
  requestId: string;
  ip?: string;
  userAgent?: string;
  beforeJson?: string;
  afterJson?: string;
  createdAt?: string;
};

export type RateLimitRule = {
  name: string;
  limit: number;
  windowSeconds: number;
};

export type RateLimitOverview = {
  enabled: boolean;
  localFallbackEnabled: boolean;
  redisAvailable: boolean;
  localCounterSize: number;
  stats?: Record<string, { hits: number; blocked: number }>;
  rules: RateLimitRule[];
};
