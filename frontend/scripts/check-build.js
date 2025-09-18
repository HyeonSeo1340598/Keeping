#!/usr/bin/env node

const fs = require('fs')
const path = require('path')

/**
 * 빌드 전 검증 스크립트
 */

console.log('🔍 빌드 전 검증을 시작합니다...\n')

let hasErrors = false

// 1. 필수 파일 존재 확인
const requiredFiles = [
  'package.json',
  'next.config.ts',
  'tsconfig.json',
  'src/app/layout.tsx',
]

console.log('📁 필수 파일 검증...')
requiredFiles.forEach(file => {
  if (!fs.existsSync(file)) {
    console.error(`❌ 필수 파일이 없습니다: ${file}`)
    hasErrors = true
  } else {
    console.log(`✅ ${file}`)
  }
})

// 2. package.json 검증
console.log('\n📦 package.json 검증...')
try {
  const packageJson = JSON.parse(fs.readFileSync('package.json', 'utf8'))
  
  // 필수 스크립트 확인
  const requiredScripts = ['dev', 'build', 'start']
  requiredScripts.forEach(script => {
    if (!packageJson.scripts || !packageJson.scripts[script]) {
      console.error(`❌ 필수 스크립트가 없습니다: ${script}`)
      hasErrors = true
    } else {
      console.log(`✅ script: ${script}`)
    }
  })

  // 필수 의존성 확인
  const requiredDeps = ['next', 'react', 'react-dom']
  requiredDeps.forEach(dep => {
    if (!packageJson.dependencies || !packageJson.dependencies[dep]) {
      console.error(`❌ 필수 의존성이 없습니다: ${dep}`)
      hasErrors = true
    } else {
      console.log(`✅ dependency: ${dep}`)
    }
  })
} catch (error) {
  console.error('❌ package.json 파싱 오류:', error.message)
  hasErrors = true
}

// 3. TypeScript 설정 검증
console.log('\n⚙️  TypeScript 설정 검증...')
try {
  const tsconfig = JSON.parse(fs.readFileSync('tsconfig.json', 'utf8'))
  
  // 필수 설정 확인
  if (!tsconfig.compilerOptions) {
    console.error('❌ tsconfig.json에 compilerOptions가 없습니다')
    hasErrors = true
  } else {
    const requiredOptions = ['jsx', 'module', 'moduleResolution']
    requiredOptions.forEach(option => {
      if (!tsconfig.compilerOptions[option]) {
        console.error(`❌ 필수 TypeScript 옵션이 없습니다: ${option}`)
        hasErrors = true
      } else {
        console.log(`✅ ${option}: ${tsconfig.compilerOptions[option]}`)
      }
    })
  }
} catch (error) {
  console.error('❌ tsconfig.json 파싱 오류:', error.message)
  hasErrors = true
}

// 4. 환경 변수 템플릿 확인
console.log('\n🌍 환경 변수 템플릿 검증...')
if (fs.existsSync('env.example')) {
  console.log('✅ env.example 파일이 존재합니다')
  
  // .env 파일 존재 확인 (경고만)
  if (!fs.existsSync('.env') && !fs.existsSync('.env.local')) {
    console.warn('⚠️  .env 또는 .env.local 파일이 없습니다. env.example을 참고하여 생성하세요.')
  }
} else {
  console.warn('⚠️  env.example 파일이 없습니다')
}

// 5. 기본 디렉터리 구조 확인
console.log('\n📂 디렉터리 구조 검증...')
const requiredDirs = [
  'src',
  'src/app',
  'src/components',
  'public'
]

requiredDirs.forEach(dir => {
  if (!fs.existsSync(dir)) {
    console.error(`❌ 필수 디렉터리가 없습니다: ${dir}`)
    hasErrors = true
  } else {
    console.log(`✅ ${dir}`)
  }
})

// 6. 결과 출력
console.log('\n' + '='.repeat(50))
if (hasErrors) {
  console.error('❌ 빌드 전 검증에서 오류가 발견되었습니다.')
  console.error('위의 오류들을 수정한 후 다시 빌드를 시도하세요.')
  process.exit(1)
} else {
  console.log('✅ 모든 검증을 통과했습니다. 빌드를 진행할 수 있습니다.')
  process.exit(0)
}

