package com.lcg.ycjy.bean

import com.alibaba.fastjson.annotation.JSONField
import java.io.Serializable

data class Course(
    var adminId: String? = null, // 0
    var categoryId: String? = null, // 0
    var categoryName: String? = null,
    var classHour: String? = null,
    var classSectionResponseList: ArrayList<ClassSectionResponse>? = null,
    var content: String? = null,
    var createTime: String? = null,
    var descr: String? = null,
    var enterpriseId: String? = null, // 0
    var id: String? = null, // 0
    var imageInput: String? = null,
    var participationNum: Int? = null, // 0
    var refuseReason: String? = null,
    var sort: Int? = null, // 0
    var status: Int? = null, // 0
    var tagId: String? = null, // 0
    var title: String? = null,
    var updateTime: String? = null,
    var visibleRole: String? = null,
    var visit: String? = null,
    var categoryList: ArrayList<Tag>? = null,
) : Serializable {
    @JSONField(name = "isLive")
    var live: Int? = null // 0

    /**是否参与：0：否，1：是*/
    @JSONField(name = "isParticipation")
    var participation: Int? = null // 0

    /**是否被收藏:0否 1是*/
    @JSONField(name = "isCollect")
    var collection: Int? = null // 0
}

data class ClassSectionResponse(
    var address: String? = null, // null
    var classTeacher: ClassTeacher? = null, // null
    var createTime: String? = null, // 2022-07-09 22:19:53
    var curriculumId: String? = null, // 1
    var id: String? = null, // 13
    var imageInput: String? = null, // null
    var sort: Int? = null, // null
    var status: Int? = null, // 1
    var teacherId: String? = null, // null
    var title: String? = null, // 3434
    var updateTime: String? = null, // 2022-07-04 00:26:02
    var videoPlay: VideoPlay? = null
) : Serializable {
    @JSONField(name = "isLive")
    var live: Int? = null // 0
}

data class ClassTeacher(
    var createTime: String? = null, // 2022-04-17 13:54:50
    var id: String? = null, // 10
    var imageInput: String? = null, // tgzximage/public/maintain/2021/12/25/63969148b6c4447d918124fd810c1da5m2h9aiylly.jpg
    var name: String? = null, // 讲师1
    var sort: Int? = null, // 0
    var status: Int? = null, // 10
    var synopsis: String? = null, // 营销电器讲解
    var updateTime: String? = null // 2022-04-17 13:54:50
) : Serializable

data class VideoPlay(
    var playAuth: String? = null, // eyJTZWN1cml0eVRva2VuIjoiQ0FJU2h3TjFxNkZ0NUIyeWZTaklyNWZZRWZuVHRaUnM1cVd6Wm1EYmsxUmlYcnBoZ3FIcGlEejJJSDlJZEhWb0FPOGZ2dlUwbTJ0WTdQc1psck1xRjhZZEdSQ2JOWlVydDhvSHJGTDlKcExGc3QySjZyOEpqc1ZWcVBoRC9VYXBzdlhKYXNEVkVmbDJFNVhFTWlJUi8wMGU2TC8rY2lyWXBUWEhWYlNDbFo5Z2FQa09Rd0M4ZGtBb0xkeEtKd3hrMnQxNFVtWFdPYVNDUHdMU2htUEJMVXhtdldnR2wyUnp1NHV5M3ZPZDVoZlpwMXI4eE80YXhlTDBQb1AyVjgxbExacGxlc3FwM0k0U2M3YmFnaFpVNGdscjhxbHg3c3BCNVN5Vmt0eVdHVWhKL3phTElvaXQ3TnBqZmlCMGVvUUFQb3BGcC9YNmp2QWF3UExVbTliWXhncGhCOFIrWGo3RFpZYXV4N0d6ZW9XVE84MCthS3p3TmxuVXo5bUxMZU9WaVE0L1ptOEJQdzQ0RUxoSWFGMElVRTF5R21DQ2QvWDRvZ3VSUDF6N0VwTG9pdjltamNCSHFIeno1c2VQS2xTMVJMR1U3RDBWSUpkVWJUbHphRUpHZ1RTNExmWldJbGNUS0FNOVd1MlBNYXgzYlFGRHI1M3ZzVGJiWHpaYjBtcHR1UG56ZDE0Sk9CS2cxMUtVR29BQmNmeTg3QnloeE9YN2lyNXJ1ZjZZR1JhK0piemRPQjRNVkJmYTgyU2ZYWEx5S3lnYkZuNHJxRzErdFhhNWFTSURoQm4wTGV6Z0RJczU5N1ZvNmdGaGJpWlVwWDI5QzIwai9EeG9hWXB2dENLdFF5MkdFbjNXYUE5QWljQkVZT0hPbUFSbFVsd3lDMzBmclorYXdob09OUDgxL3djNnZkdGg3THNjUno2ZGUrOD0iLCJBdXRoSW5mbyI6IntcIkNJXCI6XCJqZUZteFRLT2FQRlc3ZDFubUkyMTQ3U01vNmFnY25TSFloL1BMZlE4UjQ1NitVcGxyZGpiTVpnQ1Fvd0hWa29JXCIsXCJDYWxsZXJcIjpcImlBYVJnaVFPbEJwVXhsSlVGeG11SXpuZ3MxU2pvR0hEOG5ZTDFWVDhjMkE9XCIsXCJFeHBpcmVUaW1lXCI6XCIyMDIyLTA3LTEwVDA3OjAxOjA4WlwiLFwiTWVkaWFJZFwiOlwiOThiNWJiNTI5MTlhNDRiOWJiNjBlZWRmNjBjMTc5NTBcIixcIlNpZ25hdHVyZVwiOlwiUldBcXVHOGRYUHhZRi9JWWlVQ2plTlJzczM4PVwifSIsIlZpZGVvTWV0YSI6eyJTdGF0dXMiOiJOb3JtYWwiLCJWaWRlb0lkIjoiOThiNWJiNTI5MTlhNDRiOWJiNjBlZWRmNjBjMTc5NTAiLCJUaXRsZSI6Iua1i+ivlS5hdmkiLCJDb3ZlclVSTCI6Imh0dHA6Ly9vdXRpbi1jM2M3YmM3MGZmMzExMWVjODVjNjAwMTYzZTFjNjBkYy5vc3MtY24tc2hhbmdoYWkuYWxpeXVuY3MuY29tL2ltYWdlL2NvdmVyLzBBMDJEOUFFOEE4RTQwQzY5NDBDQUVCNTY5ODlFQjE5LTYtMi5wbmc/RXhwaXJlcz0xNjU3NDM5OTY4Jk9TU0FjY2Vzc0tleUlkPUxUQUlya3diMjFLeUdqSmwmU2lnbmF0dXJlPVpLdUpCVlFobmh6cGhjWXlSempLNHljT3VFVSUzRCIsIkR1cmF0aW9uIjo4NDcuOH0sIkFjY2Vzc0tleUlkIjoiU1RTLk5UbVpDZ1hLTVFnWGRGandUN1I1TW1kQmoiLCJBY2Nlc3NLZXlTZWNyZXQiOiIybkFxZDJlZU5yMUZ6RTlEakw1V3F1SDlYUXRVdTU4UGhOckFadm5UZ3VkNiIsIlJlZ2lvbiI6ImNuLXNoYW5naGFpIiwiQ3VzdG9tZXJJZCI6MTQxMDQ0NzA2MzE2ODU5NH0=
    var requestId: String? = null, // 5665A17D-81CC-5D51-A81A-7AB95B8FCC0C
    var videoMeta: VideoMeta? = null
) : Serializable

data class VideoMeta(
    var coverURL: String? = null, // http://outin-c3c7bc70ff3111ec85c600163e1c60dc.oss-cn-shanghai.aliyuncs.com/image/cover/0A02D9AE8A8E40C6940CAEB56989EB19-6-2.png?Expires=1657439968&OSSAccessKeyId=LTAIrkwb21KyGjJl&Signature=ZKuJBVQhnhzphcYyRzjK4ycOuEU%3D
    var duration: Float? = null, // 847.8
    var status: String? = null, // Normal
    var title: String? = null, // 测试.avi
    var videoId: String? = null // 98b5bb52919a44b9bb60eedf60c17950
) : Serializable