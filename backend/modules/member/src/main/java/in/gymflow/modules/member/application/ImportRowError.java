package in.gymflow.modules.member.application;

import in.gymflow.modules.member.domain.ImportErrorCode;

record ImportRowError(String fieldName, ImportErrorCode errorCode, String detail) {
}
