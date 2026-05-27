import { Routes } from '@angular/router';
import { StudentList } from './pages/student-list/student-list';
import { StudentForm } from './pages/student-form/student-form';
import { StudentView } from './pages/student-view/student-view';

export const studentRoutes: Routes = [
  { path: '', component: StudentList },
  { path: 'add', component: StudentForm },
  { path: 'edit/:id', component: StudentForm },
  { path: 'view/:id', component: StudentView }
];