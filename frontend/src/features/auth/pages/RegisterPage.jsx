import RegisterForm from '../components/RegisterForm.jsx';
import Card from '../../../components/ui/Card.jsx';

export default function RegisterPage() {
  return (
    <div className="mx-auto max-w-md px-4 py-12">
      <Card className="p-6">
        <RegisterForm />
      </Card>
    </div>
  );
}
