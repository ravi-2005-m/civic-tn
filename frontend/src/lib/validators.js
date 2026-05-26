import * as yup from 'yup';

export const loginSchema = yup.object({
  email: yup
    .string()
    .required('validation.required')
    .email('validation.emailInvalid'),
  password: yup
    .string()
    .required('validation.required')
    .min(8, 'validation.passwordMin'),
  rememberMe: yup.boolean(),
});

export const registerSchema = yup.object({
  name: yup.string().required('validation.required').min(2, 'validation.required'),
  email: yup
    .string()
    .required('validation.required')
    .email('validation.emailInvalid'),
  phone: yup
    .string()
    .required('validation.required')
    .matches(/^[0-9]{10}$/, 'validation.phoneInvalid'),
  pincode: yup
    .string()
    .required('validation.required')
    .matches(/^[0-9]{6}$/, 'validation.pincodeInvalid'),
  password: yup
    .string()
    .required('validation.required')
    .min(8, 'validation.passwordMin'),
});

export const otpSchema = yup.object({
  code: yup
    .string()
    .required('validation.required')
    .matches(/^[0-9]{6}$/, 'validation.otpInvalid'),
});

export const postSchema = yup.object({
  title: yup
    .string()
    .required('validation.required')
    .min(5, 'validation.titleLength')
    .max(200, 'validation.titleLength'),
  body: yup
    .string()
    .required('validation.required')
    .min(10, 'validation.bodyLength')
    .max(10000, 'validation.bodyLength'),
  type: yup
    .string()
    .required('validation.required')
    .oneOf(['GRIEVANCE', 'APPRECIATION']),
  category: yup
    .string()
    .required('validation.required')
    .oneOf(['ROADS', 'WATER', 'HEALTHCARE', 'EDUCATION', 'LAW_ORDER', 'ELECTRICITY', 'OTHER']),
  anonymous: yup.boolean(),
});

export const commentSchema = yup.object({
  body: yup
    .string()
    .required('validation.required')
    .min(1, 'validation.commentLength')
    .max(2000, 'validation.commentLength'),
});
